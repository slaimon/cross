package cross;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaccia del servizio remoto Cross
 * */
public interface CrossInterface extends Remote {

    /**
     * Registrazione a CROSS. Lo username dell’utente deve essere univoco.
     * @throws AuthenticationException se lo username è già in uso.
     * @return true sse la registrazione è andata a buon fine.
     */
    public boolean register(String username, String password)
        throws  RemoteException,
                AuthenticationException;
    
    /**
     * Permette ad un utente già registrato di aggiornare la password di accesso al servizio.
     * La nuova password non può essere uguale alla precedente ed un utente attualmente loggato
     * non può aggiornare la propria password.
     * @throws AuthenticationException se la vecchia password non è corretta
     * o lo username non esiste.
     * @throws LoginStatusException se l'utente è loggato.
     * @throws IllegalArgumentException se le due password coincidono.
     * @return true sse la modifica delle credenziali è andata a buon fine.
     */
    public boolean updateCredentials(String username, String oldPassword, String newPassword)
        throws  RemoteException,
                AuthenticationException,
                LoginStatusException,
                IllegalArgumentException;
    
    /**
     * Login di un utente già registrato per accedere al servizio.
     * @throws AuthenticationException in caso di parametri errati.
     * @throws LoginStatusException se l'utente è già loggato.
     * @return true sse il login è andato a buon fine.
     */
    public boolean login(String username, String password) 
        throws  RemoteException,
                LoginStatusException,
                AuthenticationException;

    /**
     * Logout di un utente registrato e loggato.
     * @throws LoginStatusException se l'utente non è loggato.
     * @return true sse il logout è andato a buon fine.
     */
    public boolean logout(String username) 
        throws  RemoteException,
                LoginStatusException;
}
