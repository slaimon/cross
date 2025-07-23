package cross.server;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.Gson;

import cross.replies.LoginReply;
import cross.replies.Reply;

public class RequestHandler {
    private static Gson gson = new Gson();
    private static Set<String> acceptedCommands = Set.of(
        "register",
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

    public RequestHandler(ServerState database) {
        this.database = database;
    }

    public String handle(String request) {
        // controlla se la richiesta è ben formata
        ErrorReply error = validateRequest(request);
        if (error != null)
            return serialize(error);
        
        // ....????
        
        return serialize(handleCommand(request));
    }

    private <T extends Message> String serialize(T message) {
        return gson.toJson(message);
    }
    private <T extends Request> T deserializeRequest(String request, Class<T> replyClass) {
        System.out.printf("Received: %s\n", request);
        return gson.fromJson(request, replyClass);
    }

    private Reply handleCommand(String request) {
        return new LoginReply(100);
    }
}
