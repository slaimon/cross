package cross;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;

import cross.exceptions.CommunicationException;

/**
 * Classe astratta che rappresenta un gestore generico di messaggi,
 * in grado di inviare e ricevere messaggi, connettendosi a un server
 * se necessario, oppure ponendosi in ascolto su un socket fornito. 
 */
public abstract class MessageHandler {
    protected Socket socket = null;
    protected PrintWriter out = null;
    protected JsonReader in = null;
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

    private JsonReader createReader(Socket socket)
        throws IOException
    {
        return new JsonReader
            (new BufferedReader
                (new InputStreamReader
                    (socket.getInputStream())));
    }

    /**
     * Crea un nuovo MessageHandler.
     */
    public MessageHandler() {
        this.gson = new Gson();
    }

    /**
     * Crea un nuovo MessageHandler fornendogli un Socket già aperto su cui
     * attendere nuovi messaggi e inviare le risposte.
     * Adatto a uno Handler lato server.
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
            this.in = createReader(socket);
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
        throws CommunicationException
    {
        try {
            if (out != null)
                out.close();
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            throw new CommunicationException("Error closing Socket", e);
        }
    }

    /**
     * Invia un messaggio attraverso la connessione aperta precedentemente.
     * 
     * @param message messaggio da inviare.
     */
    protected abstract void send(Message message);

    /**
     * Riceve un oggetto JSON attraverso la connessione aperta precedentemente.
     * 
     * @return il messaggio ricevuto sotto forma di oggetto serializzato in JSON.
     */
    protected abstract JsonObject receive();
}
