package cross.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;

import cross.Message;
import cross.User;
import cross.exceptions.AuthenticationException;
import cross.replies.*;
import cross.requests.*;

public class RequestHandler {
    private static Gson gson;
    static {
        gson = new GsonBuilder()
            .registerTypeAdapter(Request.class, new RequestDeserializer())
            .create();
    }
    private UserBook users;
    private User user;
    private boolean mustQuit = false;

    public RequestHandler(ServerState database) {
        this.users = database.getUserBook();
    }

    public boolean mustQuit() {
        return this.mustQuit;
    }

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

    private <T extends Message> String serialize(T message) {
        return gson.toJson(message);
    }

    private LoginReply handleLogin(LoginRequest request) {
        if (user != null)
            return new LoginReply("user already logged in");
        
        try {
            user = users.getUser(request.getUsername());
        } catch (AuthenticationException e) {
            this.mustQuit = true;
            return new LoginReply("credentials mismatch or invalid username");
        }

        if (!user.testPassword(request.getPassword())) {
            this.mustQuit = true;
            return new LoginReply("credentials mismatch or invalid username");
        }
        
        return new LoginReply("OK");
    }

    private LogoutReply handleLogout(LogoutRequest request) {
        if (user == null)
            return new LogoutReply("user not logged in or generic error");
        
        user = null;
        this.mustQuit = true;
        return new LogoutReply("OK");
    }

    private UpdateCredentialsReply handleUpdateCredentials(UpdateCredentialsRequest request) {
        if (user != null)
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

    private Reply handleOperation(Request request) {
        if (request instanceof LoginRequest)
            return handleLogin((LoginRequest) request);
        if (request instanceof LogoutRequest)
            return handleLogout((LogoutRequest) request);
        if (request instanceof UpdateCredentialsRequest)
            return handleUpdateCredentials((UpdateCredentialsRequest) request);
        
        String operation = request.getRequestType().toString();
        return new ErrorReply("Unimplemented operation \"" + operation + "\"");
    }
}
