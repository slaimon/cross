package cross.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.User;
import cross.RegistrationInterface;
import cross.RegistrationService;

public class Server {
    private String serverName;
    private int serverPort;
    private String serviceName;
    private int registryPort;

    private Map<String, User> users;

    public Server(String serverName, int serverPort, String serviceName, int registryPort) {
        this.users = new ConcurrentHashMap<>();
        this.serverName = serverName;
        this.serverPort = serverPort;
        this.serviceName = serviceName;
        this.registryPort = registryPort;
    }

    public void startRegistrationService(String serviceName, int port) {
        try {
            RegistrationService service = new RegistrationService(this.users);
            RegistrationInterface stub =
                (RegistrationInterface) UnicastRemoteObject.exportObject(service, 0);

            Registry r = LocateRegistry.createRegistry(port);
            r.rebind(serviceName, stub);

            System.out.printf("Server ready (%s:%d) \n", serviceName, port);
        } catch (RemoteException e) {
            System.err.printf("Registration service error: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    public void run() {
        startRegistrationService(this.serviceName, this.registryPort);
    }
}
