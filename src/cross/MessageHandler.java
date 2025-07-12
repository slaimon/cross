package cross;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

import com.google.gson.Gson;

import cross.exceptions.CommunicationException;

public abstract class MessageHandler {
    protected Socket socket = null;
    protected PrintWriter out = null;
    protected Gson gson;

    protected String name;
    protected int port;

    public MessageHandler(String name, int port) {
        this.name = name;
        this.port = port;
        this.gson = new Gson();
    }

    protected void connect(String name, int port) 
        throws CommunicationException
    {
        try {
            this.socket = new Socket(InetAddress.getByName(name), port);
            this.out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),"UTF-8")),true);
        } catch (IOException e) {
            throw new CommunicationException("Failed to connect", e);
        }
    }

    protected void disconnect()
        throws IOException
    {
        try {
            if (out != null)
                out.close();
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            System.err.printf("Error closing connection: %s\n", e.getMessage());
        }
    }

    protected abstract void send(Message message);
}
