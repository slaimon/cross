package cross;

import java.io.PrintWriter;
import java.net.Socket;

import com.google.gson.Gson;

public abstract class MessageHandler {
    protected Socket socket = null;
    protected PrintWriter out = null;
    protected Gson gson;

    protected abstract void send(Message message);
}
