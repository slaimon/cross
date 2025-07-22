package cross.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.User;
import cross.exceptions.CommunicationException;
import cross.RegistrationInterface;
import cross.RegistrationService;

public class Server {
    private static int corePoolSize = 10;
    private static int maximumPoolSize = 10;
    private static int sessionTimeout = 300000; // 300s = 5 min

    private int serverPort;
    private String serviceName;
    private int registryPort;

    private Map<String, User> users;
    private ExecutorService clientHandlerPool;
	
    private void listenForNewClients() {
        try (ServerSocket server = new ServerSocket(serverPort)) {
            while(true) {
                Socket client = server.accept();
                client.setSoTimeout(sessionTimeout);
                try {
                    clientHandlerPool.submit(new Worker(client));
                } catch (CommunicationException e) {
                    System.out.print("Error reading client socket");
                }
            }
        } catch (IOException e) {
            System.out.printf("Error while closing server socket: %s\n", e.getMessage());
        }
    }

    public Server(int serverPort, String serviceName, int registryPort) {
        this.users = new ConcurrentHashMap<>();
        this.serverPort = serverPort;
        this.serviceName = serviceName;
        this.registryPort = registryPort;

        clientHandlerPool = new ThreadPoolExecutor
            (corePoolSize, maximumPoolSize,
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>());
    }

    public void startRegistrationService(String name, int port) {
        try {
            RegistrationService service = new RegistrationService(this.users);
            RegistrationInterface stub =
                (RegistrationInterface) UnicastRemoteObject.exportObject(service, 0);

            Registry r = LocateRegistry.createRegistry(port);
            r.rebind(name, stub);
        } catch (RemoteException e) {
            System.err.printf("Registration service error: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    public void run() {
        startRegistrationService(this.serviceName, this.registryPort);
        System.out.printf("""
            Server ready
                registration service @ %s:%d
                listening port %d
            """, this.serviceName, this.registryPort, this.serverPort);
        listenForNewClients();
    }
}
