package cross.client;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import com.google.gson.Gson;

import cross.Message;
import cross.Messenger;
import cross.RegistrationInterface;
import cross.exceptions.CommunicationException;
import cross.exceptions.AuthenticationException;
import cross.requests.*;

/**
 * Messanger di CROSS, lato client.
 * 
 * In aggiunta alle funzionalità di un normale Messenger, questa sottoclasse
 * si occupa anche di stabilire la connessione al servizio di registrazione a
 * CROSS e di serializzare i Message in formato JSON.
 */
public class ClientMessenger extends Messenger {
    private Gson gson;
    private Registry registry;
    private RegistrationInterface registrationServer;
    private boolean isLoggedIn = false;

    /**
     * Collega il Messenger al servizio di registrazione utenti di CROSS.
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
    protected void send(Message request) {
        assertConnected();
        String JsonRequest = gson.toJson(request);
        this.out.println(JsonRequest);
    }

    /**
     * Crea un nuovo ClientMessenger.
     * 
     * @param name nome del server.
     * @param port welcome port del server.
     * @param registrationServiceName nome del servizio remoto di registrazione utenti.
     * @param registryPort numero di porta su cui è accessibile il registro oggetti remoti.
     * @throws CommunicationException
     */
    public ClientMessenger(String name, int port, String registrationServiceName, int registryPort)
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
            connect(this.name, this.port);
            isLoggedIn = true;
        }
        send(new LoginRequest(username, password));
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
            send(new LogoutRequest());
            disconnect();
            isLoggedIn = false;
        }
        else throw new IllegalStateException("Trying to log out while already logged out");
    }
}
