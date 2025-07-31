package cross.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cross.exceptions.AuthenticationException;

/**
 * UserBook rappresenta un elenco di utenti e delle loro password.
 * Supporta operazioni di creazione, lookup e modifica delle credenziali.
 * Le credenziali vengono immagazzinate in modo "sicuro" usando un PasswordHasher.
 */
public class UserBook {
    private transient PasswordHasher hasher;
    // Mappa da username a password criptate
    private Map<String, HashedPassword> users;

    /**
     * Crea un nuovo UserBook vuoto.
     * @param config configurazione del server.
     */
    public UserBook(ServerConfig config) {
        this.users = new ConcurrentHashMap<>();
        this.hasher = new PasswordHasher(config.minSaltLength(), config.maxSaltLength());
    }
    
    /**
     * Crea un nuovo UserBook a partire da una mappa preesistente.
     * @param users mappa da username a hash.
     * @param config configurazione del server.
     */
    public UserBook(Map<String, HashedPassword> users, ServerConfig config) {
        this.users = users;
        this.hasher = new PasswordHasher(config.minSaltLength(), config.maxSaltLength());
    }

    /**
     * Restituisce la mappa di hash che descrive questo UserBook.
     * @return mappa da username a hash.
     */
    public Map<String, HashedPassword> getData() {
        return users;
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
     * @throws AuthenticationException se il nome utente è già in uso.
     */
    public synchronized void createUser(String username, String password)
        throws AuthenticationException
    {
        if (isRegistered(username)) {
            throw new AuthenticationException("Extant username");
        }

        setPassword(username, password);
    }

    /**
     * Verifica se la password è corretta.
     * @param username nome utente.
     * @param password password da verificare.
     * @return true sse l'utente è registrato AND la password è corretta.
     */
    public synchronized boolean testPassword(String username, String password) {
        // recupera lo hash dell'utente
        HashedPassword storedHash = users.get(username);
        if (storedHash == null) {
            return false;
        }

        // calcola lo hash della password e confrontala con lo hash nel database
        HashedPassword incomingHash = hasher.hash(password, storedHash.getSalt());
        if (!storedHash.equals(incomingHash)) {
            return false;
        }

        return true;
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
        if (users.get(username) == null) {
            throw new AuthenticationException("No such username");
        }

        if (!testPassword(username, old_password)) {
            throw new AuthenticationException("Incorrect password");
        }

        setPassword(username, new_password);
    }

    /**
     * Associa la password al nome utente in modo sicuro.
     * Viene creato un nuovo salt per ogni chiamata a questo metodo. 
     * @param username nome utente.
     * @param password nuova password.
     */
    private synchronized void setPassword(String username, String password) {
        HashedPassword hash = hasher.hash(password, hasher.newSalt());
        users.put(username, hash);
    }
}
