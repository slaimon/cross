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
    public Worker(Socket client, ServerState database) 
        throws CommunicationException
    {
        this.client = client;
        this.messenger = new Messenger(client);
        this.handler = new RequestHandler(database);
    }

    @Override
    public void run() {
        System.out.printf("Deployed worker for task %d\n", client.getPort());
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            while (true) {
                String request = messenger.receive();
                System.out.printf("(%d) >> %s\n", client.getPort(), request);
                String reply = handler.handle(request);
                System.out.printf("(%d) << %s\n", client.getPort(), reply);
                messenger.send(reply);
                if (handler.mustQuit()) {
                    System.out.printf("task %d is finished\n", client.getPort());
                    break;
                }
            }
        } catch (IOException e) {
            System.err.printf("Failed to read input stream: %s\n", e.getMessage());
        } finally {
            try {
                System.out.printf("Closing connection at %s\n", client.getPort());
                messenger.disconnect();
            } catch (CommunicationException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}
