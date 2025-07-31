package cross.server.persistence;

import java.io.IOException;

import cross.Persistence;
import cross.server.ServerState;

/**
 * Un PersistenceWorker si occupa di serializzare su file lo stato interno del server
 * ogni volta che viene lanciato.
 */
public class PersistenceWorker implements Runnable {
    private ServerState database;
    private String filename;

    /**
     * Crea un nuovo PersistenceWorker.
     * @param database stato interno del server da serializzare.
     * @param filename percorso e nome del file su cui serializzare il database.
     */
    public PersistenceWorker(ServerState database, String filename) {
        this.database = database;
        this.filename = filename;
    }

    @Override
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
