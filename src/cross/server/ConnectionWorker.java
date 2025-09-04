package cross.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

import cross.comm.Messenger;
import cross.exceptions.CommunicationException;

/**
 * Un ConnectionWorker si occupa di gestire la connessione con un Client.
 * Opera in un semplice ciclo: ricevi richiesta, elabora, invia risposta.
 */
public class ConnectionWorker implements Runnable {
    private Socket client;
    private Messenger messenger;
    private RequestHandler handler;
    private String task_id;
    
    /**
     * Crea un nuovo ConnectionWorker per servire il client.
     * @param client socket su cui il Client è connesso.
     * @param database stato interno del server.
     * @throws CommunicationException se c'è un errore nella lettura del socket.
     */
    public ConnectionWorker(Socket client, ServerState database) 
        throws CommunicationException
    {
        this.client = client;
        this.messenger = new Messenger(client);
        this.handler = new RequestHandler(database);
    }

    @Override
    public void run() {
        // Userei client.getRemoteAddress() se tutti gli IP remoti non fossero il localhost.
        // In questo caso, client.getPort() è più coinciso
        this.task_id = String.valueOf(client.getPort());
        System.out.printf("Deployed worker for task %s\n", task_id);

        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            while (true) {
                // TODO: messenger.receive usa BufferedReader.readLine che NON è interrompibile
                // questo significa che, quando il threadpool si spegne, i worker non hanno modo
                // di chiudere la connessione in maniera "graceful" (es. invia un messaggio di errore).
                String request = messenger.receive();
                //System.out.printf("(%s) >> %s\n", task_id, request);
                String reply = handler.handle(request);
                //System.out.printf("(%s) << %s\n", task_id, reply);
                messenger.send(reply);
                if (handler.mustQuit()) {
                    System.out.printf("Task %s is finished\n", task_id);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.printf("%s: %s\n", task_id, e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                System.out.printf("Closing connection at %s\n", task_id);
                messenger.disconnect();
            } catch (CommunicationException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}
