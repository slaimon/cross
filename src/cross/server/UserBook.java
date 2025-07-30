package cross.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cross.exceptions.AuthenticationException;

/**
 * UserBook rappresenta un elenco di utenti e delle loro password.
 * Supporta operazioni di creazione, lookup e modifica delle credenziali.
 */
public class UserBook {
    // Mappa da username a password
    private Map<String, String> users;

    /**
     * Crea un nuovo UserBook vuoto.
     */
    public UserBook() {
        users = new ConcurrentHashMap<>();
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
    public void createUser(String username, String password)
        throws AuthenticationException
    {
        if(users.putIfAbsent(username, password) != null) {
            throw new AuthenticationException("Extant username");
        }
    }

    /**
     * Verifica se la password è corretta.
     * @param username nome utente.
     * @param password password da verificare.
     * @return true sse l'utente è registrato AND la password è corretta.
     */
    public boolean testPassword(String username, String password) {
        if (users.get(username) == null)
            return false;
        if (!users.get(username).equals(password))
            return false;
        return true;
    }

    /**
     * Modifica la password dell'utente.
     * @param username utente la cui password è da modificare.
     * @param old_password password attuale.
     * @param new_password password desiderata.
     * @throws AuthenticationException se l'utente non esiste o se la vecchia password non è corretta.
     */
    public void setNewPassword(String username, String old_password, String new_password)
        throws AuthenticationException
    {
        String password = users.get(username);
        if (password == null) {
            throw new AuthenticationException("No such username");
        }
        if (!password.equals(old_password)) {
            throw new AuthenticationException("Incorrect password");
        }
        String result = users.put(username, new_password);
        assert(result.equals(old_password));
    }
}
