package cross.client;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.comm.Messenger;
import cross.RegistrationInterface;
import cross.exceptions.CommunicationException;

/**
 * Messanger di CROSS, lato client.
 * 
 * In aggiunta alle funzionalità di un normale Messenger, questa sottoclasse
 * si occupa anche di stabilire la connessione al servizio di registrazione a CROSS.
 */
public class ClientMessenger extends Messenger {
    private Registry registry;
    private RegistrationInterface registrationServer;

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

    public RegistrationInterface remoteInterface() {
        return registrationServer;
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
}
