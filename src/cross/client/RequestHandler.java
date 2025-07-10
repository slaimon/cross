package cross.client;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.RegistrationInterface;
import cross.InvalidUsernameException;

public class RequestHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;

    private int requestPort;

    private void connectToRegistrationService(String serviceName, int registryPort) {
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registrationServer = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            System.err.printf("Error: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    public void register(String username, String password)
        throws  InvalidUsernameException,
                RemoteException
    {
        this.registrationServer.register(username, password);
    } 

    public RequestHandler(int requestPort, String serviceName, int registryPort) {
        this.requestPort = requestPort;
        connectToRegistrationService(serviceName, registryPort);
    }
}
