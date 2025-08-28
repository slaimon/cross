package cross.server;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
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
    // nomi file di persistenza
    private static String filename_config = "server-config.json";
    private static String filename_database = "server-database.json";

    private ServerConfig config;
    private ServerState database;
    private String path_config;
    private String path_database;

    private ExecutorService clientHandlerPool;
    private ScheduledFuture<?> persistence = null;
    private ScheduledFuture<?> notification = null;

    // funzione da registrare come Shutdown Hook
    private Thread shutdown = new Thread(() -> {
        System.out.println("Shutting down server...");
        if (notification != null) {
            notification.cancel(false);
        }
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

    /**
     * Crea un nuovo server CROSS.
     * @param serverDirectory directory dove si trovano i file di persistenza.
     */
    public Server(String serverDirectory) {
        this.path_config = serverDirectory + "/" + filename_config;
        this.path_database = serverDirectory + "/" + filename_database;
        this.config = loadConfig(path_config);
        this.database = loadState(path_database, config);

        // TODO: decidere se mantenere FixedThreadPool e se sì cambiare ServerConfig
        clientHandlerPool = Executors.newFixedThreadPool(config.maxPoolSize());
    }
	
    /**
     * Welcome Loop del server.
     */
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

    /**
     * Inizializza il servizio di registrazione dei nuovi utenti.
     */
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

    /**
     * Inizializza il thread di persistenza per venire lanciato a intervalli regolari.
     */
    private void schedulePersistence() {
        ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);
        
        this.persistence = scheduler.scheduleWithFixedDelay
            (new PersistenceWorker(database, path_database), 
            config.persistenceDelayMinutes(),
            config.persistenceDelayMinutes(),
            TimeUnit.MINUTES);
    }

    private void scheduleNotification() {
        ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);
        
        this.notification = scheduler.scheduleWithFixedDelay
            (new NotificationWorker(database),
            config.notificationDelaySeconds(),
            config.notificationDelaySeconds(),
            TimeUnit.SECONDS);
    }

    /**
     * Carica la configurazione del server da file.
     * @param filename percorso e nome del file di configurazione. 
     * @return configurazione del server.
     */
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

    /**
     * Carica il database del server da file.
     * @param filename nome del file di database.
     * @param config configurazione del server.
     * @return database del server.
     */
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

    /**
     * Lancia il server CROSS.
     */
    public void run() {
        startRegistrationService();
        schedulePersistence();
        scheduleNotification();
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
