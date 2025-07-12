package cross.client;

import java.io.IOException;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.Message;
import cross.MessageHandler;
import cross.RegistrationInterface;
import cross.exceptions.CommunicationException;
import cross.exceptions.AuthenticationException;
import cross.requests.*;

/**
 * MessageHandler lato client.
 * 
 * Offre dei metodi per inviare comandi al server e interpretare le risposte.
 */
public class RequestHandler extends MessageHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;
    private boolean isLoggedIn = false;

    /**
     * Lancia una IllegalStateException se l'utente non è collegato.
     * Ad uso di debug, non deve essere usato per validare l'autenticazione dell'utente a cose normali.
     */
    private void assertLoggedIn() {
        if (!isLoggedIn) {
            throw new IllegalStateException("Connection is not established.");
        }
    }

    /**
     * Collega lo Handler al servizio di registrazione utenti di CROSS.
     * 
     * @param serviceName nome del servizio remoto.
     * @param registryPort numero di porta su cui è accessibile il registro oggetti remoti.
     * @throws CommunicationException se non è possibile contattare il servizio.
     */
    private void connectToRegistrationService(String serviceName, int registryPort)
        throws CommunicationException
    {
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registrationServer = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            throw new CommunicationException("Failed to connect to registration service", e);
        }
    }

    /**
     * Invia una richiesta attraverso la connessione aperta precedentemente.
     * 
     * @param request richiesta da inviare.
     */
    @Override
    protected void send(Message request) {
        assertLoggedIn();
        String jsonRequest = gson.toJson(request);
        this.out.println(jsonRequest);
    }

    /**
     * Crea un nuovo RequestHandler lato client.
     * 
     * @param name nome del server.
     * @param port welcome port del server.
     * @param registrationServiceName nome del servizio remoto di registrazione utenti.
     * @param registryPort numero di porta su cui è accessibile il registro oggetti remoti.
     * @throws CommunicationException
     */
    public RequestHandler(String name, int port, String registrationServiceName, int registryPort)
        throws CommunicationException
    {
        super(name, port);
        connectToRegistrationService(registrationServiceName, registryPort);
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
            this.registrationServer.register(username, password);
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
        connect(this.name, this.port);
        send(new UpdateCredentialsRequest(username, old_password, new_password));
        // receive reply...
        disconnect();
    }

    /**
     * Richiedi la connessione al server con le credenziali fornite.
     * @param username
     * @param password
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void login(String username, String password)
        throws CommunicationException
    {
        if (!isLoggedIn) {
            connect(name, port);
            isLoggedIn = true;
        }
        send(new LoginRequest(username, password));
    }

    /**
     * Richiedi la chiusura della sessione.
     * 
     * @throws CommunicationException se c'è stato un errore di comunicazione con il server.
     */
    public void logout()
        throws CommunicationException
    {
        if (isLoggedIn) try {
            send(new LogoutRequest());
            disconnect();
            isLoggedIn = false;
        } catch (IOException e) {
            throw new CommunicationException("Error while closing Socket", e);
        }
        else throw new IllegalStateException("Trying to log out while already logged out");
    }
}
