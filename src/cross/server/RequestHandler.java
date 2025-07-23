package cross.server;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import cross.Message;
import cross.User;
import cross.exceptions.CommunicationException;
import cross.replies.*;
import cross.requests.*;

public class RequestHandler {
    private static Gson gson;
    static {
        gson = new GsonBuilder()
            .registerTypeAdapter(Request.class, new RequestDeserializer())
            .create();
    }
    private static Set<String> acceptedCommands = Set.of(
        "updateCredentials",
        "login",
        "logout",
        "cancelOrder"
    );
    private static Set<String> acceptedOrders = Set.of(
        "insertLimitOrder",
        "insertMarketOrder",
        "insertStopOrder"
    );
    private static Set<String> acceptedOperations;
    static {
        acceptedOperations = new HashSet<>();
        acceptedOperations.addAll(acceptedCommands);
        acceptedOperations.addAll(acceptedOrders);
        acceptedOperations.add("getPriceHistory");
        acceptedOperations = Collections.unmodifiableSet(acceptedOperations);
    }
    private ServerState database;
    private User user;

    public RequestHandler(ServerState database) {
        this.database = database;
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

        return serialize(handleOperation(requestObject));
    }

    private <T extends Message> String serialize(T message) {
        return gson.toJson(message);
    }

    private Reply handleOperation(Request request) {
        if (request instanceof LoginRequest)
            return new LoginReply(100);
        
        String operation = request.getRequestType().toString();
        return new ErrorReply("Unimplemented operation \"" + operation + "\"");
    }
}
