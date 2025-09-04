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
import cross.history.TradeHistory;
import cross.history.TradeHistoryAdapter;
import cross.server.persistence.PersistenceWorker;
import cross.server.persistence.UserBookDeserializer;
import cross.RegistrationInterface;
import cross.RegistrationService;
import cross.Persistence;

public class Server {
    // nomi file di persistenza
    private static String CONFIG_FILENAME = "server-config.json";
    private static String DATABASE_FILENAME = "server-database.json";
    private static String OLD_HISTORY_FILENAME = "storicoOrdini.json";

    private ServerConfig config;
    private ServerState database;
    private String serverDirectory;
    private String path_database;
    private String path_config;

    private ExecutorService clientHandlerPool;
    private PersistenceWorker persistenceWorker = null;
    private ScheduledFuture<?> persistence = null;
    private ScheduledFuture<?> notification = null;

    // funzione da registrare come Shutdown Hook
    private Thread shutdown = new Thread(() -> {
        System.out.println("Shutting down server...");
        if (notification != null)
            notification.cancel(false);
        if (persistence != null)
            persistence.cancel(false);
        if (clientHandlerPool != null)
            clientHandlerPool.shutdownNow();
        if (persistenceWorker != null)
            persistenceWorker.run();
    });

    /**
     * Crea un nuovo server CROSS.
     * @param serverDirectory directory dove si trovano i file di persistenza.
     */
    public Server(String serverDirectory) {
        this.serverDirectory = serverDirectory;
        this.path_config = serverDirectory + "/" + CONFIG_FILENAME;
        this.path_database = serverDirectory + "/" + DATABASE_FILENAME;
        this.config = loadConfig();
        this.database = loadState(config);

        // TODO: decidere se mantenere FixedThreadPool e se sì cambiare ServerConfig
        clientHandlerPool = Executors.newFixedThreadPool(config.maxPoolSize());
        Thread priceAlertWorker = new Thread (
            new PriceAlertWorker(database, config)
        );
        priceAlertWorker.setDaemon(true);
        priceAlertWorker.start();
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

            Registry r = LocateRegistry.createRegistry(config.RMIRegistryPort());
            r.rebind(config.RMIServiceName(), stub);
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
        
        persistenceWorker = new PersistenceWorker(database, path_database);
        this.persistence = scheduler.scheduleWithFixedDelay
            (persistenceWorker, 
            config.persistenceDelayMinutes(),
            config.persistenceDelayMinutes(),
            TimeUnit.MINUTES);
    }

    private void scheduleNotification() {
        ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);
        
        this.notification = scheduler.scheduleWithFixedDelay
            (new NotificationWorker(database, config),
            config.notificationDelaySeconds(),
            config.notificationDelaySeconds(),
            TimeUnit.SECONDS);
    }

    /**
     * Carica la configurazione del server da file.
     * @param filename percorso e nome del file di configurazione. 
     * @return configurazione del server.
     */
    private ServerConfig loadConfig() {
        try {
            System.out.printf("Loading configuration from %s\n", path_config);
            return Persistence.loadObject(path_config, ServerConfig.class);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load configuration file %s\n", path_config);
            System.err.println(e.getMessage());
            System.err.println("Falling back to default settings");

            ServerConfig config = new ServerConfig();
            try {
                Persistence.saveObject(path_config, config);
            } catch (IOException e1) {
                System.err.printf("Failed to save default settings to file %s\n", path_config);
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
    private ServerState loadState(ServerConfig config) {
        Gson gson = new GsonBuilder()
                            .registerTypeAdapter(
                                UserBook.class,
                                new UserBookDeserializer(config))
                            .registerTypeAdapter(
                                TradeHistory.class,
                                new TradeHistoryAdapter())
                            .create();

        ServerState database;
        try {
            System.out.printf("Loading database from %s\n", path_database);
            database = Persistence.loadObject(
                            path_database,
                            ServerState.class,
                            gson);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load database file %s\n", path_database);
            System.err.println(e.getMessage());
            System.err.println("Creating an empty database");

            database = new ServerState(config);
        }

        // aggiungiamo i dati storici presenti in storicoOrdini.json
        TradeHistory oldHistory;
        String old_path = serverDirectory + "/" + OLD_HISTORY_FILENAME;
        try{
            oldHistory = Persistence.loadObject(
                old_path,
                TradeHistory.class,
                gson);
            database.setOldHistory(oldHistory);
        } catch(IOException | JsonSyntaxException e) {
            System.err.println("WARNING: Failed to load historical data: " + e.getMessage());
        }

        return database;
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
            """, config.RMIServiceName(),
                 config.RMIRegistryPort(),
                 config.acceptPort());
        listenForNewClients();
    }
}
