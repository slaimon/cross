package cross.server.persistence;

import java.io.IOException;

import cross.Persistence;
import cross.server.ServerState;

public class PersistenceWorker implements Runnable {
    private ServerState database;
    private String filename;

    public PersistenceWorker(ServerState database, String filename) {
        this.database = database;
        this.filename = filename;
    }

    public void run() {
        System.out.printf("Saving server database to %s\n", filename);
        try {
            synchronized (database) {
                Persistence.saveObject(filename, database);
            }
        } catch (IOException e) {
            System.err.printf("WARNING: Failed to save database to file %s\n", filename);
            System.err.println(e.getMessage());
        }
    }
}
