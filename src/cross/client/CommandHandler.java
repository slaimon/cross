package cross.client;

import java.io.IOException;
import java.rmi.RemoteException;
import java.time.YearMonth;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import cross.exceptions.*;
import cross.history.TradeDay;
import cross.transactions.*;
import cross.comm.requests.*;
import cross.comm.replies.*;

/**
 * Un CommandHandler offre metodi per inviare richieste al server di CROSS.
 * Riceve comandi dal client e li traduce in richieste; inoltra le richieste
 * al server e si pone in attesa di risposta; infine interpreta tale risposta
 * e comunica al client l'esito dell'operazione.
 */
public class CommandHandler {
    private String username = null;
    private Gson gson;
    private ClientMessenger messenger;

    /**
     * Crea un nuovo CommandHandler pronto a comunicare verso un server specificato.
     * @param name nome dell'host.
     * @param port welcome port dell'host.
     * @param registrationServiceName nome del servizio di registrazione a CROSS.
     * @param registryPort porta da cui è accessibile il registro dei servizi remoti.
     */
    public CommandHandler(ClientConfig config) {
        gson = new Gson();
        try {
            messenger = new ClientMessenger(
                config.serverAddress(),
                config.serverPort(),
                config.RMIServiceName(),
                config.RMIRegistryPort()
            );
        } catch (CommunicationException e) {
            System.out.println("Failed to connect to CROSS.");
            System.exit(1);
        }
    }

    /**
     * @return true sse l'utente è loggato.
     */
    public boolean isLoggedIn() {
        return (username != null);
    }

    /**
     * @return username con cui l'utente è loggato, oppure `null` se non è loggato.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Registra un nuovo utente a CROSS.
     * 
     * @param username nome utente richiesto.
     * @param password password.
     * @throws AuthenticationException se il nome utente richiesto non è disponibile.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void register(String username, String password)
        throws  AuthenticationException,
                CommunicationException
    {
        try {
            messenger.remoteInterface().register(username, password);
        } catch (RemoteException e) {
            throw new CommunicationException("Failed to reach the registration service", e);
        }
    }

    /**
     * Richiedi la modifica della password. è necessario NON essere loggati.
     * 
     * @param username
     * @param old_password password corrente.
     * @param new_password nuova password.
     * @throws AuthenticationException se le credenziali fornite non sono valide.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void updateCredentials(String username, String old_password, String new_password)
        throws  AuthenticationException,
                CommunicationException
    {
        if (isLoggedIn()) {
            throw new AuthenticationException("Cannot update credentials while logged in");
        }
        
        messenger.connect();
        sendRequest(new UpdateCredentialsRequest(username, old_password, new_password));

        try {
            awaitCommandReply(UpdateCredentialsReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        } finally {
            messenger.disconnect();
        }
    }

    /**
     * Richiedi il login al server con le credenziali fornite.
     * Crea una connessione persistente.
     * 
     * @param username
     * @param password
     * @throws AuthenticationException se il server rifiuta il login o se il login è già effettuato.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void login(String username, String password)
        throws  AuthenticationException,
                CommunicationException
    {
        if (isLoggedIn()) {
            throw new AuthenticationException("User is already logged in");
        }

        messenger.connect();
        sendRequest(new LoginRequest(username, password));

        try {
            awaitCommandReply(LoginReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }

        this.username = username;
    }

    /**
     * Richiedi la chiusura della sessione. è necessario avere effettuato il login.
     * 
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void logout()
        throws  AuthenticationException,
                CommunicationException
    {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You are not logged in");
        }

        sendRequest(new LogoutRequest());
        try {
            awaitCommandReply(LogoutReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }

        messenger.disconnect();
        this.username = null;
    }

    public int order(OrderType type, OrderSide side, int size, int price)
        throws  AuthenticationException,
                CommunicationException,
                OrderException
    {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You are not logged in");
        }

        Request request = null;
        if (type.equals(OrderType.limit)) {
            request = new LimitOrderRequest(side, size, price);
        } else if (type.equals(OrderType.market)) {
            request = new MarketOrderRequest(side, size);
        } else if (type.equals(OrderType.stop)) {
            request = new StopOrderRequest(side, size, price);
        } else {
            throw new IllegalStateException("Illegal order type");
        }

        sendRequest(request);
        int orderId = awaitOrderReply();

        return orderId;
    }

    /**
     * Invia una richiesta di cancellazione dell'ordine.
     * @param orderID
     * @throws AuthenticationException
     * @throws CommunicationException
     */
    public void cancelOrder(int orderID)
        throws  AuthenticationException,
                CommunicationException
    {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You are not logged in");
        }

        sendRequest(
            new CancelOrderRequest(orderID)
        );

        try {
            awaitCommandReply(CancelOrderReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }
    }

    /**
     * Richiedi di ricevere una notifica quando è soddisfatta una certa condizione sul prezzo.
     * Se il flag `over` è true, la notifica sarà ricevuta quando il prezzo è maggiore o uguale
     * alla soglia `price`. Altrimenti, minore o uguale.
     * 
     * @param side quale prezzo prendere in considerazione (prezzo di acquisto o di vendita).
     * @param over flag (vedi sopra).
     * @param price soglia di prezzo.
     * @throws AuthenticationException se l'utente non è loggato.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void setPriceAlert(OrderSide side, boolean over, int price)
        throws  AuthenticationException,
                CommunicationException
    {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You need to be logged in");
        }

        sendRequest(
            new PriceAlertRequest(side, over, price)
        );

        try {
            awaitCommandReply(PriceAlertReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }
    }

    public List<TradeDay> getPriceHistory(YearMonth month)
        throws  CommunicationException,
                ErrorReplyException
    {
        if (!isLoggedIn()) {
            messenger.connect();
        }

        DataReply reply;
        sendRequest(new PriceHistoryRequest(month));
        try {
            reply = awaitDataReply(PriceHistoryReply.class);
        } finally {
            if (!isLoggedIn()) {
                messenger.disconnect();
            }
        }

        return ((PriceHistoryReply) reply).getDays();
    }

    /**
     * Deserializza la stringa interpretandola come un tipo di risposta.
     * @param reply stringa di risposta.
     * @param replyClass classe specifica della risposta. 
     * @return oggetto risposta.
     */
    private <T extends Reply> T deserialize(String reply, Class<T> replyClass) {
        //System.out.printf("Received from server: %s\n", reply);
        return gson.fromJson(reply, replyClass);
    }

    /**
     * Invia un oggetto richiesta al server.
     * @param request richiesta da inviare.
     */
    private void sendRequest(Request request) {
        messenger.send(gson.toJson(request));
    }

    /**
     * Blocca il thread in attesa di una risposta di tipo CommandReply.
     * @param replyClass classe specifica della risposta attesa.
     * @return oggetto risposta.
     */
    private <T extends CommandReply> void awaitCommandReply(Class<T> replyClass)
        throws  CommunicationException,
                ErrorReplyException
    {
        try {
            CommandReply reply = deserialize(messenger.receive(), replyClass);
            if(reply.getResponseCode() != CommandReply.OK) {
                throw new ErrorReplyException(reply);
            }
        } catch (IOException e) {
            throw new CommunicationException(e.getMessage());
        } catch (JsonSyntaxException e) {
            throw new CommunicationException("Failed to parse the server's response");
        }
    }

    private int awaitOrderReply()
        throws  CommunicationException,
                OrderException
    {
        try {
            OrderReply reply = deserialize(messenger.receive(), OrderReply.class);
            return reply.getId();
        } catch (IOException e) {
            throw new CommunicationException(e.getMessage());
        } catch (JsonSyntaxException e) {
            throw new CommunicationException("Failed to parse the server's response");
        }
    }

    private <T extends DataReply> DataReply awaitDataReply(Class<T> replyClass)
        throws  CommunicationException,
                ErrorReplyException
    {
        DataReply reply;
        try {
            reply = deserialize(messenger.receive(), replyClass);
            if (!reply.getStatus()) {
                throw new ErrorReplyException("Server reply is empty");
            }
        } catch (IOException e) {
            throw new CommunicationException(e.getMessage());
        } catch (JsonSyntaxException e) {
            throw new CommunicationException("Failed to parse the server's response");
        }

        return reply;
    }
}
