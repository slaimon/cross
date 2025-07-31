package cross.server;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.*;

import cross.exceptions.CommunicationException;
import cross.server.persistence.PersistenceWorker;
import cross.server.persistence.UserBookDeserializer;
import cross.RegistrationInterface;
import cross.RegistrationService;
import cross.Persistence;

public class Server {
    private static String filename_config = "server-config.json";
    private static String filename_database = "server-database.json";

    private ServerConfig config;
    private ServerState database;
    private String path_config;
    private String path_database;

    private ExecutorService clientHandlerPool;
    private ScheduledFuture<?> persistence = null;
    private Thread shutdown = new Thread(() -> {
        System.out.println("Shutting down server...");
        if (persistence != null) {
            persistence.cancel(false);
        }
        clientHandlerPool.shutdownNow();
        try {
            Persistence.saveObject(path_database, database);
        } catch (IOException e) {
            System.err.printf("Failed to save the database to %s\n", path_database);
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

    public Server(String serverDirectory) {
        this.path_config = serverDirectory + "/" + filename_config;
        this.path_database = serverDirectory + "/" + filename_database;
        this.config = loadConfig(path_config);
        this.database = loadState(path_database, config);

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
            (new PersistenceWorker(database, path_database), 
            config.persistenceDelayMinutes(),
            config.persistenceDelayMinutes(),
            TimeUnit.MINUTES);
    }

    private ServerConfig loadConfig(String filename) {
        try {
            System.out.printf("Loading configuration from %s\n", filename);
            return Persistence.loadObject(filename, ServerConfig.class);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load configuration file %s\n", filename);
            System.err.println(e.getMessage());
            System.err.println("Falling back to default settings");

            ServerConfig config = new ServerConfig();
            try {
                Persistence.saveObject(filename, config);
            } catch (IOException e1) {
                System.err.printf("Failed to save default settings to file %s\n", filename);
            }
            return config;
        }
    }

    private ServerState loadState(String filename, ServerConfig config) {
        Gson gson = new GsonBuilder()
                            .registerTypeAdapter(
                                UserBook.class,
                                new UserBookDeserializer(config))
                            .create();
        try {
            System.out.printf("Loading database from %s\n", filename);
            return Persistence.loadObject(
                            filename,
                            ServerState.class,
                            gson);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load database file %s\n", filename);
            System.err.println(e.getMessage());
            System.err.println("Creating an empty database");

            return new ServerState(config);
        }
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
