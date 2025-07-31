package cross.server;

/**
 * La classe ServerState rappresenta tutto il database del server:
 *  - libro utenti
 *  - order book
 *  - storico ordini evasi
 * ...
 */
public class ServerState {
    private UserBook userbook;
    
    /**
     * Crea un nuovo database vuoto.
     * @param config configurazione del server.
     */
    public ServerState(ServerConfig config) {
        this.userbook = new UserBook(config);
    }

    public UserBook getUserBook() {
        return userbook;
    }
}
