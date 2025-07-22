package cross.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

import cross.Messenger;
import cross.exceptions.CommunicationException;

public class Worker implements Runnable {
    private Socket client;
    private Messenger messenger;
    private RequestHandler handler;
    
    // TODO ServerState dovrebbe includere OrderBook, database utenti e password, etc...
    // tutto ciò che il worker deve poter leggere e/o modificare. 
    public Worker(Socket client /* , ServerState state*/) 
        throws CommunicationException
    {
        this.client = client;
        this.messenger = new Messenger(client);
        this.handler = new RequestHandler(/* state */);
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            while (true) {
                String request = messenger.receive();
                System.out.println(request);
                String reply = handler.handle(request);
                messenger.send(reply);
            }
        } catch (IOException e) {
            System.err.printf("Failed to read input stream: %s\n", e.getMessage());
        }
    }
}
