package cross.comm;

import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.PrintWriter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import cross.exceptions.CommunicationException;

/**
 * Rappresenta il gestore di una connessione.
 * In grado di inviare e ricevere messaggi, connettendosi a un server
 * se necessario, oppure ponendosi in ascolto su un socket fornito. 
 */
public class Messenger {
    protected Socket socket = null;
    protected PrintWriter out = null;
    protected BufferedReader in = null;

    protected String name = null;
    protected int port = -1;

    /**
     * Restituisce true sse il socket è collegato a uno host.
     */
    public boolean isConnected() {
        return socket.isConnected() && !socket.isClosed();
    }

    /**
     * Restituisce true sse questo Messenger ha uno host predefinito a cui collegarsi.
     */
    public boolean hasTarget() {
        return name != null && port != -1;
    }

    /**
     * Lancia una IllegalStateException se il Messenger non è collegato.
     */
    protected void assertConnected() {
        if (!isConnected()) {
            throw new IllegalStateException("Connection is not established.");
        }
    }

    /**
     * Crea il dispositivo di scrittura.
     * 
     * @param socket Socket su cui scrivere.
     * @return dispositivo pronto per la scrittura sul Socket.
     * @throws IOException se non riesce a leggere lo Stream del Socket.
     */
    protected static PrintWriter createWriter(Socket socket)
        throws IOException
    {
        return new PrintWriter
            (new BufferedWriter
                (new OutputStreamWriter
                    (socket.getOutputStream(),"UTF-8")),
            true);
    }

    /**
     * Crea il dispositivo di lettura.
     * 
     * @param socket Socket da leggere.
     * @return dispositivo pronto per la lettura del Socket.
     * @throws IOException se non riesce a leggere lo Stream del Socket.
     */
    protected static BufferedReader createReader(Socket socket)
        throws IOException
    {
        return new BufferedReader
                (new InputStreamReader
                    (socket.getInputStream()));
    }

    /**
     * Crea un nuovo Messenger fornendogli un Socket già aperto su cui
     * attendere nuovi messaggi e inviare le risposte.
     * Adatto a un Messenger lato server.
     * 
     * @param socket il socket da ascoltare.
     * @throws CommunicationException se non riesce a leggere lo Stream del Socket.
     */
    public Messenger(Socket socket) 
        throws CommunicationException
    {
        PrintWriter out;
        BufferedReader in;

        try {
            out = createWriter(socket);
            in = createReader(socket);
        } catch (IOException e) {
            throw new CommunicationException("Failed to read socket", e);
        }

        this.socket = socket;
        this.out = out;
        this.in = in;
    }

    /**
     * Crea un nuovo Messenger fornendo nome e porta dell'interlocutore.
     * Adatto a uno Messenger lato client.
     * 
     * @param name nome dell'host.
     * @param port numero di porta su cui l'host è in ascolto.
     */
    public Messenger(String name, int port) {
        this.name = name;
        this.port = port;
    }

    /**
     * Imposta il target di connessione del Messenger.
     * 
     * @param name nome dell'host a cui connettersi.
     * @param port porta su cui lo host è in ascolto.
     */
    public void setTarget(String name, int port) {
        this.name = name;
        this.port = port;
    }

    /**
     * Connette il Messenger all'host target, se esiste.
     * 
     * @throws CommunicationException se la connessione non è riuscita.
     */
    public void connect()
        throws CommunicationException
    {
        if (!this.hasTarget()) {
            throw new IllegalStateException("No target host defined for Messenger");
        }
        try {
            this.socket = new Socket(InetAddress.getByName(this.name), this.port);
            this.out = createWriter(socket);
            this.in = createReader(socket);
        } catch (IOException e) {
            throw new CommunicationException("Failed to connect", e);
        }
    }

    /**
     * Chiude il Socket.
     * 
     * @throws CommunicationException se avviene un errore durante la chiusura del Socket.
     */
    public void disconnect()
        throws CommunicationException
    {
        try {
            if (out != null)
                out.close();
            if (in != null)
                in.close();
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            throw new CommunicationException("Error closing Socket", e);
        }
    }

    /**
     * Invia una stringa attraverso la connessione aperta precedentemente.
     * 
     * @param message messaggio da inviare.
     */
    public void send(String message) {
        assertConnected();
        this.out.println(message);
    }

    /**
     * Riceve una stringa attraverso la connessione aperta precedentemente.
     * 
     * @return il messaggio ricevuto
     * @throws IOException in caso di errore I/O
     */
    public String receive()
        throws IOException
    {
        assertConnected();
        String message = in.readLine();
        if (message == null) {
            throw new IOException("Connection closed from the other end");
        }
        return message;
    }
}
