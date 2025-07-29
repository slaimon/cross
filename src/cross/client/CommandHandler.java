package cross.client;

import java.io.IOException;
import java.rmi.RemoteException;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import cross.exceptions.*;
import cross.requests.*;
import cross.replies.*;

public class CommandHandler {
    private boolean isLoggedIn = false;
    private Gson gson;
    private ClientMessenger messenger;

    private <T extends Reply> T deserialize(String reply, Class<T> replyClass) {
        System.out.printf("Received from server: %s\n", reply);
        return gson.fromJson(reply, replyClass);
    }

    private void sendRequest(Request request) {
        messenger.send(gson.toJson(request));
    }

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

    public CommandHandler(String name, int port, String registrationServiceName, int registryPort) {
        gson = new Gson();
        try {
            messenger = new ClientMessenger(name, port, registrationServiceName, registryPort);
        } catch (CommunicationException e) {
            System.out.println("Failed to connect to CROSS.");
            System.exit(1);
        }
    }

    /**
     * Restituisce true sse l'utente è loggato.
     */
    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    /**
     * Registra un nuovo utente a CROSS.
     * 
     * @param username
     * @param password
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
        if (isLoggedIn) {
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
        if (isLoggedIn) {
            throw new AuthenticationException("User is already logged in");
        }

        messenger.connect();
        sendRequest(new LoginRequest(username, password));

        try {
            awaitCommandReply(LoginReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }

        isLoggedIn = true;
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
        if (!isLoggedIn) {
            throw new AuthenticationException("You are not logged in");
        }

        sendRequest(new LogoutRequest());
        try {
            awaitCommandReply(LogoutReply.class);
        } catch (ErrorReplyException e) {
            throw new AuthenticationException(e.getMessage());
        }

        messenger.disconnect();
        isLoggedIn = false;
    }
}
