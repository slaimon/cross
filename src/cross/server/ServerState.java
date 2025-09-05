package cross.server;

import cross.comm.notifications.PriceAlertSet;
import cross.history.TradeHistory;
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
    private PriceAlertSet priceAlerts;
    private TradeHistory oldHistory; // non deve essere serializzato
    
    /**
     * Crea un nuovo database vuoto.
     * @param config configurazione del server.
     */
    public ServerState(ServerConfig config) {
        this.userbook = new UserBook(config);
        this.orderbook = new OrderBook();
        this.priceAlerts = new PriceAlertSet();
        this.oldHistory = new TradeHistory();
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

    public void setOldHistory(TradeHistory history) {
        this.oldHistory = history;
    }

    public TradeHistory getOldHistory() {
        return oldHistory;
    }
}
