package cross.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cross.exceptions.AuthenticationException;
import cross.exceptions.CommunicationException;
import cross.exceptions.UserNotFoundException;

/**
 * UserBook rappresenta un elenco di utenti e delle loro password.
 * Supporta operazioni di creazione, lookup e modifica delle credenziali.
 * Le credenziali vengono immagazzinate in modo "sicuro" usando un PasswordHasher.
 */
public class UserBook {
    private int notificationPort;
    private transient PasswordHasher hasher;
    // Mappa da username a password criptate
    private Map<String, User> users;

    /**
     * Crea un nuovo UserBook vuoto.
     * @param config configurazione del server.
     */
    public UserBook(ServerConfig config) {
        this.users = new ConcurrentHashMap<>();
        this.hasher = new PasswordHasher(config.hashPasswords(), config.saltLength());
        this.notificationPort = config.getNotificationPort();
    }
    
    /**
     * Crea un nuovo UserBook a partire da una mappa preesistente.
     * @param users mappa da username a hash.
     * @param config configurazione del server.
     */
    public UserBook(Map<String, User> users, ServerConfig config) {
        this.users = users;
        this.hasher = new PasswordHasher(config.hashPasswords(), config.saltLength());
    }

    /**
     * Controlla se l'utente è registrato in questo UserBook.
     * @param username nome utente da verificare.
     * @return true sse l'utente è già registrato.
     */
    public boolean isRegistered(String username) {
        if (users.get(username) == null)
            return false;
        return true;
    }

    /**
     * Registra un nuovo utente nello UserBook.
     * @param username nome utente.
     * @param password password.
     * @return l'utente appena creato.
     * @throws AuthenticationException se il nome utente è già in uso.
     */
    public synchronized User createUser(String username, String password)
        throws AuthenticationException
    {
        if (isRegistered(username)) {
            throw new AuthenticationException("Extant username");
        }

        String salt = hasher.newSalt();
        String hash = hasher.hash(password, salt);
        User user = new User(username, hash, salt);

        users.put(username, user);
        return user;
    }

    public synchronized InetAddress getAddress(String username)
        throws UserNotFoundException
    {
        if (!isRegistered(username)) {
            throw new UserNotFoundException();
        }
        return users.get(username).getAddress();
    }

    public void sendUDP(String username, String message)
        throws CommunicationException
    {
        InetAddress address = null;

        try {
            address = getAddress(username);
        } catch (UserNotFoundException e) {
            throw new CommunicationException("Cannot notify user " + username + ": user not found.");
        }

        if (address == null) {
            throw new CommunicationException("Cannot notify user " + username + ": unknown address.");
        }

        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(
            buffer,
            buffer.length,
            address,
            notificationPort
        );

        try (DatagramSocket client = new DatagramSocket()) {
            client.send(packet);
        } catch (IOException e) {
            throw new CommunicationException("Cannot notify user " + username + ": could not send datagram.");
        }
    }

    /**
     * Verifica se la password è corretta.
     * @param username nome utente.
     * @param password password da verificare.
     * @return true sse l'utente è registrato AND la password è corretta.
     */
    public synchronized boolean testPassword(String username, String password) {
        // recupera lo hash dell'utente
        User user = users.get(username);
        if (user == null) {
            return false;
        }
        String hash = user.getPasswordHash();
        String salt = user.getSalt();

        // confronta la password con lo hash nel database
        return hasher.validate(hash, salt, password);
    }

    /**
     * Modifica la password dell'utente.
     * @param username utente la cui password è da modificare.
     * @param old_password password attuale.
     * @param new_password password desiderata.
     * @throws AuthenticationException se l'utente non esiste o se la vecchia password non è corretta.
     */
    public synchronized void setNewPassword(String username, String old_password, String new_password)
        throws AuthenticationException
    {
        User user = users.get(username);
        if (user == null) {
            throw new AuthenticationException("No such username");
        }
        if (!testPassword(username, old_password)) {
            throw new AuthenticationException("Incorrect password");
        }

        String salt = hasher.newSalt();
        String hash = hasher.hash(new_password, salt);
        user.setPassword(hash, salt);
    }
}
