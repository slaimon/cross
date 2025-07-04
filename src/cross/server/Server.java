package cross.server;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.CrossRegistrationInterface;
import cross.CrossRegistrationService;

public class Server {
    public void run (int port, String serviceName){
        try {
            CrossRegistrationService service = new CrossRegistrationService();
            CrossRegistrationInterface stub = (CrossRegistrationInterface) UnicastRemoteObject.exportObject(service, 0);

            Registry r = LocateRegistry.createRegistry(port);
            r.rebind(serviceName, stub);

            System.out.printf("Server ready (%s:%d) \n", serviceName, port);
        } catch ( RemoteException e ){
            System.err.printf("Service error: %s\n", e.getMessage());
        }
    }
}
