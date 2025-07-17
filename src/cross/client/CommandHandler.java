package cross.client;

import java.rmi.RemoteException;

import cross.exceptions.AuthenticationException;
import cross.exceptions.CommunicationException;
import cross.requests.LoginRequest;
import cross.requests.LogoutRequest;
import cross.requests.UpdateCredentialsRequest;

public class CommandHandler {
    private boolean isLoggedIn = false;
    ClientMessenger messenger;

    public CommandHandler(String name, int port, String registrationServiceName, int registryPort) {
        try {
            messenger = new ClientMessenger(name, port, registrationServiceName, registryPort);
        } catch (CommunicationException e) {
            System.out.println("Failed to connect to CROSS.");
            System.exit(1);
        }
    }

    /**
     * Restituisce true sse l'utente è loggato.
     */
    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    /**
     * Registra un nuovo utente a CROSS.
     * 
     * @param username
     * @param password
     * @throws AuthenticationException se il nome utente richiesto non è disponibile.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void register(String username, String password)
        throws  AuthenticationException,
                CommunicationException
    {
        try {
            messenger.remoteInterface().register(username, password);
        } catch (RemoteException e) {
            throw new CommunicationException("Failed to reach the registration service", e);
        }
    }

    /**
     * Richiedi la modifica della password. è necessario NON essere loggati.
     * 
     * @param username
     * @param old_password password corrente.
     * @param new_password nuova password.
     * @throws AuthenticationException se le credenziali fornite non sono valide.
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void updateCredentials(String username, String old_password, String new_password)
        throws  AuthenticationException,
                CommunicationException
    {
        messenger.connect();
        messenger.send(new UpdateCredentialsRequest(username, old_password, new_password));
        // receive reply...
        messenger.disconnect();
    }

    /**
     * Richiedi il login al server con le credenziali fornite.
     * Crea una connessione persistente.
     * 
     * @param username
     * @param password
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void login(String username, String password)
        throws CommunicationException
    {
        if (!isLoggedIn) {
            messenger.connect();
            isLoggedIn = true;
        }
        messenger.send(new LoginRequest(username, password));
    }

    /**
     * Richiedi la chiusura della sessione. è necessario avere effettuato il login.
     * 
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void logout()
        throws CommunicationException
    {
        if (isLoggedIn) {
            messenger.send(new LogoutRequest());
            messenger.disconnect();
            isLoggedIn = false;
        }
        else throw new IllegalStateException("Trying to log out while already logged out");
    }
}
