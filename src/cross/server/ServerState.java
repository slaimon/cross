package cross.server;

import cross.server.orderbook.OrderBook;

/**
 * La classe ServerState rappresenta tutto il database del server:
 *  - libro utenti
 *  - order book
 *  - storico ordini evasi
 * ...
 */
public class ServerState {
    private UserBook userbook;
    private OrderBook orderbook;
    
    /**
     * Crea un nuovo database vuoto.
     * @param config configurazione del server.
     */
    public ServerState(ServerConfig config) {
        this.userbook = new UserBook(config);
        this.orderbook = new OrderBook();
    }

    public UserBook getUserBook() {
        return userbook;
    }

    public OrderBook getOrderBook() {
        return orderbook;
    }
}
