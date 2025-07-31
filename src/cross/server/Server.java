package cross.server;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.exceptions.CommunicationException;
import cross.RegistrationInterface;
import cross.RegistrationService;
import cross.Persistence;

public class Server {
    private ServerConfig config;
    private ServerState database;
    private ExecutorService clientHandlerPool;
    private ScheduledFuture<?> persistence = null;
    private Thread shutdown = new Thread(() -> {
        System.out.println("Shutting down server...");
        if (persistence != null) {
            persistence.cancel(false);
        }
        clientHandlerPool.shutdownNow();
        try {
            Persistence.saveObject(config.databaseFile(), database);
        } catch (IOException e) {
            System.err.printf("Failed to save the database to %s\n", config.databaseFile());
            System.err.println(e.getMessage());
        }
    });
	
    private void listenForNewClients() {
        try (ServerSocket server = new ServerSocket(config.acceptPort())) {
            while(true) {
                Socket client = server.accept();
                client.setSoTimeout(config.sessionTimeoutMinutes()*60000);
                try {
                    clientHandlerPool.submit(new ConnectionWorker(client, database));
                } catch (CommunicationException e) {
                    System.out.print("Error reading client socket");
                }
            }
        } catch (IOException e) {
            System.out.printf("Error while closing server socket: %s\n", e.getMessage());
        }
    }

    public Server(String config_file) {
        try {
            this.config = Persistence.loadObject(config_file, ServerConfig.class);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load configuration file %s\n", config_file);
            System.err.println(e.getMessage());
            System.err.println("Falling back to default settings");
            this.config = new ServerConfig();
        }
        this.database = new ServerState(config);

        // TODO: possibile semplificare questo costruttore? FixedThreadPool etc...
        // o forse meglio ancora usare un threadpool di dimensione variabile
        clientHandlerPool = new ThreadPoolExecutor
            (config.corePoolSize(), config.maxPoolSize(),
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>());
    }

    private void startRegistrationService() {
        try {
            RegistrationService service = new RegistrationService(database);
            RegistrationInterface stub =
                (RegistrationInterface) UnicastRemoteObject.exportObject(service, 0);

            Registry r = LocateRegistry.createRegistry(config.registryPort());
            r.rebind(config.serviceName(), stub);
        } catch (RemoteException e) {
            System.err.printf("Registration service error: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    private void schedulePersistence() {
        ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);
        
        this.persistence = scheduler.scheduleWithFixedDelay
            (new PersistenceWorker(database, config), 
            config.persistenceDelayMinutes(),
            config.persistenceDelayMinutes(),
            TimeUnit.MINUTES);
    }

    public void run() {
        startRegistrationService();
        schedulePersistence();
        Runtime.getRuntime().addShutdownHook(shutdown);
        System.out.printf("""
            Server ready
                registration service @ %s:%d
                listening port %d
            """, config.serviceName(),
                 config.registryPort(),
                 config.acceptPort());
        listenForNewClients();
    }
}
