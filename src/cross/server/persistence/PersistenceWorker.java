package cross.server.persistence;

import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import cross.Persistence;
import cross.history.TradeHistory;
import cross.history.TradeHistoryAdapter;
import cross.server.ServerState;
import cross.server.ServerStateSerializer;

/**
 * Un PersistenceWorker si occupa di serializzare su file lo stato interno del server
 * ogni volta che viene lanciato.
 */
public class PersistenceWorker implements Runnable {
    private Gson gson =
        new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(ServerState.class, new ServerStateSerializer())
            .registerTypeAdapter(TradeHistory.class, new TradeHistoryAdapter())
            .create();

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
                Persistence.saveObject(filename, database, gson);
            }
        } catch (IOException e) {
            System.err.printf("WARNING: Failed to save database to file %s\n", filename);
            System.err.println(e.getMessage());
        }
    }
}
