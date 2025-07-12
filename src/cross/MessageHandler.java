package cross;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

import com.google.gson.Gson;

import cross.exceptions.CommunicationException;

/**
 * Classe astratta che rappresenta un gestore generico di messaggi,
 * in grado di inviare e ricevere messaggi, connettendosi a un server
 * se necessario, oppure ponendosi in ascolto su un socket fornito. 
 */
public abstract class MessageHandler {
    protected Socket socket = null;
    protected PrintWriter out = null;
    protected Gson gson;

    protected String name = null;
    protected int port = -1;

    /**
     * Crea il dispositivo di scrittura.
     * 
     * @param socket Socket su cui scrivere.
     * @return dispositivo pronto per la scrittura sul Socket.
     * @throws IOException se non riesce a leggere lo Stream del Socket.
     */
    private PrintWriter createWriter(Socket socket)
        throws IOException
    {
        return new PrintWriter
            (new BufferedWriter
                (new OutputStreamWriter
                    (socket.getOutputStream(),"UTF-8")),
            true);
    }

    /**
     * Crea un nuovo MessageHandler.
     */
    public MessageHandler() {
        this.gson = new Gson();
    }

    /**
     * Crea un nuovo MessageHandler fornendogli un Socket su cui
     * attendere nuovi messaggi. Adatto a uno Handler lato server.
     * 
     * @param socket il socket da ascoltare.
     * @throws CommunicationException se non riesce a leggere lo Stream del Socket.
     */
    public MessageHandler(Socket socket) 
        throws CommunicationException
    {
        this();
        this.socket = socket;
        try {
            this.out = createWriter(socket);
        } catch (IOException e) {
            throw new CommunicationException("Failed to read socket", e);
        }
    }

    /**
     * Crea un nuovo MessageHandler fornendo nome e porta dell'interlocutore.
     * Adatto a uno Handler lato client.
     * 
     * @param name nome dell'host.
     * @param port numero di porta su cui l'host è in ascolto.
     */
    public MessageHandler(String name, int port) {
        this();
        this.name = name;
        this.port = port;
    }

    /**
     * Connette lo Handler all'host specificato.
     * 
     * @param name nome dell'host.
     * @param port numero di porta su cui l'host è in ascolto.
     * @throws CommunicationException se la connessione non è riuscita.
     */
    protected void connect(String name, int port) 
        throws CommunicationException
    {
        try {
            this.socket = new Socket(InetAddress.getByName(name), port);
            this.out = createWriter(socket);
        } catch (IOException e) {
            throw new CommunicationException("Failed to connect", e);
        }
    }

    /**
     * Chiude il Socket.
     * 
     * @throws IOException se avviene un errore durante la chiusura del Socket.
     */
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

    /**
     * Invia un messaggio attraverso la connessione aperta precedentemente.
     * 
     * @param message messaggio da inviare.
     * @throws IllegalStateException se la connessione non è aperta.
     */
    protected abstract void send(Message message);
}
