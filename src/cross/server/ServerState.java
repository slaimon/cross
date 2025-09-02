package cross.server;

import cross.server.orderbook.OrderBook;
import cross.server.orderbook.PriceAlertSet;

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
    private PriceAlertSet priceAlerts;
    
    /**
     * Crea un nuovo database vuoto.
     * @param config configurazione del server.
     */
    public ServerState(ServerConfig config) {
        this.userbook = new UserBook(config);
        this.orderbook = new OrderBook();
        this.priceAlerts = new PriceAlertSet();
    }

    public UserBook getUserBook() {
        return userbook;
    }

    public OrderBook getOrderBook() {
        return orderbook;
    }

    public PriceAlertSet getPriceAlerts() {
        return priceAlerts;
    }
}
