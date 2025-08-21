package cross.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;

import cross.exceptions.AuthenticationException;
import cross.server.orderbook.OrderBook;
import cross.comm.Message;
import cross.comm.replies.*;
import cross.comm.requests.*;

/**
 * Un RequestHandler si occupa di:
 *      - deserializzare le stringhe che riceve in messaggi interpretabili
 *      - eseguire le richieste che essi contengono
 */
public class RequestHandler {
    private UserBook users;
    private OrderBook orderbook;
    
    private static Gson gson;
    static {
        gson = new GsonBuilder()
            .registerTypeAdapter(Request.class, new RequestDeserializer())
            .create();
    }
    private String username = null;
    private boolean mustQuit = false;

    /**
     * Crea un nuovo RequestHandler.
     * Accetta in input il database su cui dovrà operare per soddisfare le richieste.
     * @param database stato interno del server.
     */
    public RequestHandler(ServerState database) {
        this.users = database.getUserBook();
        this.orderbook = database.getOrderBook();
    }

    /**
     * Chiama questo metodo dopo ogni chiamata a handle per sapere se è necessario chiudere la connessione.
     * @return true sse l'ultima richiesta ricevuta richiede la disconnessione dal client.
     */
    public boolean mustQuit() {
        return this.mustQuit;
    }

    /**
     * Interpreta ed esegue la richiesta. Restituisce la risposta corrispondente per il client.
     * @param request richiesta da eseguire.
     * @return stringa di risposta da inviare al client.
     */
    public String handle(String request) {
        Request requestObject;
        try {
            requestObject = gson.fromJson(request, Request.class);
        } catch (JsonSyntaxException e) {
            return serialize(new ErrorReply("The request is not valid Json"));
        } catch (JsonParseException e) {
            return serialize(new ErrorReply(e.getMessage()));
        }

        Reply reply = handleOperation(requestObject);
        return serialize(reply);
    }

    /**
     * Serializza il messaggio.
     * @param message messaggio da serializzare.
     * @return stringa Json che rappresenta il messaggio.
     */
    private <T extends Message> String serialize(T message) {
        return gson.toJson(message);
    }

    /**
     * Evade una richiesta di login.
     * @param request richiesta di login.
     * @return risposta da inviare al server.
     */
    private LoginReply login(LoginRequest request) {
        if (username != null)
            return new LoginReply("user already logged in");

        username = request.getUsername();
        if (!users.testPassword(username, request.getPassword())) {
            this.mustQuit = true;
            return new LoginReply("credentials mismatch or invalid username");
        }
        
        return new LoginReply("OK");
    }

    /**
     * Evade una richiesta di logout.
     * @param request richiesta di logout.
     * @return risposta da inviare al server.
     */
    private LogoutReply logout(LogoutRequest request) {
        if (username == null)
            return new LogoutReply("user not logged in or generic error");
        
        username = null;
        this.mustQuit = true;
        return new LogoutReply("OK");
    }

    /**
     * Evade una richiesta di cambio password.
     * @param request richiesta di cambio password.
     * @return risposta da inviare al server.
     */
    private UpdateCredentialsReply updateCredentials(UpdateCredentialsRequest request) {
        if (username != null)
            return new UpdateCredentialsReply("user currently logged in");
        
        this.mustQuit = true; // esci sempre (richiesta a connessione effimera)
        
        if (request.getOldPassword().equals(request.getNewPassword()))
            return new UpdateCredentialsReply("new password equal to old password");
        
        try {
            users.setNewPassword(request.getUsername(),
                                 request.getOldPassword(),
                                 request.getNewPassword());
            return new UpdateCredentialsReply("OK");
        } catch(AuthenticationException e) {
            return new UpdateCredentialsReply("credentials mismatch or invalid username");
        }
    }

    /**
     * Esegue la richiesta e restituisce la risposta corrispondente per il client.
     * @param request richiesta da eseguire.
     * @return risposta da inviare al client.
     */
    private Reply handleOperation(Request request) {
        if (request instanceof LoginRequest)
            return login((LoginRequest) request);
        if (request instanceof LogoutRequest)
            return logout((LogoutRequest) request);
        if (request instanceof UpdateCredentialsRequest)
            return updateCredentials((UpdateCredentialsRequest) request);
        
        String operation = request.getRequestType().toString();
        return new ErrorReply("Unimplemented operation \"" + operation + "\"");
    }
}
