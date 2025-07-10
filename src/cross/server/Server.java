package cross.server;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.RegistrationInterface;
import cross.RegistrationService;

public class Server {
    public void run (int port, String serviceName){
        try {
            RegistrationService service = new RegistrationService();
            RegistrationInterface stub = (RegistrationInterface) UnicastRemoteObject.exportObject(service, 0);

            Registry r = LocateRegistry.createRegistry(port);
            r.rebind(serviceName, stub);

            System.out.printf("Server ready (%s:%d) \n", serviceName, port);
        } catch (RemoteException e) {
            System.err.printf("Registration service error: %s\n", e.getMessage());
        }
    }
}
