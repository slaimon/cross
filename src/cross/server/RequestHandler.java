package cross.server;

import com.google.gson.Gson;

import cross.replies.LoginReply;
import cross.replies.Reply;

public class RequestHandler {
    private static Gson gson = new Gson();
    private ServerState database;

    public RequestHandler(ServerState database) {
        this.database = database;
    }

    public String handle(String request) {
        // controlla se la richiesta è ben formata
        // distingui tra command e order
        return gson.toJson(handleCommand(request));
    }

    private Reply handleCommand(String request) {
        return new LoginReply(100);
    }
}
