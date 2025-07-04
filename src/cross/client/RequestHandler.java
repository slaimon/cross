package cross.client;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.CrossRegistrationInterface;
import cross.InvalidUsernameException;

public class RequestHandler {
    private Registry registry;
    private CrossRegistrationInterface registrationServer;

    public void register(String username, String password)
        throws  InvalidUsernameException,
                RemoteException
    {
        this.registrationServer.register(username, password);
    } 

    public RequestHandler(int port, String serviceName) {
        try {
            registry = LocateRegistry.getRegistry(port);
            registrationServer = (CrossRegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            System.err.printf("Error: %s\n", e.getMessage());
            System.exit(1);
        }
    }
}
