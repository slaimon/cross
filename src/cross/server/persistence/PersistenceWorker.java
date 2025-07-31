package cross.server.persistence;

import java.io.IOException;

import cross.Persistence;
import cross.server.ServerConfig;
import cross.server.ServerState;

public class PersistenceWorker implements Runnable {
    private ServerState database;
    private ServerConfig config;

    public PersistenceWorker(ServerState database, ServerConfig config) {
        this.database = database;
        this.config = config;
    }

    public void run() {
        System.out.printf("Saving server database to %s\n", config.databaseFile());
        try {
            Persistence.saveObject(config.databaseFile(), database);
        } catch (IOException e) {
            System.err.printf("WARNING: Failed to save database to file %s\n", config.databaseFile());
            System.err.println(e.getMessage());
        }
    }
}
