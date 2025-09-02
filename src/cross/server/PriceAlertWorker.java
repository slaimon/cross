package cross.server;

import cross.server.orderbook.PriceAlertSet;

public class PriceAlertWorker implements Runnable {
    PriceAlertSet priceAlerts;

    public PriceAlertWorker(ServerState database, ServerConfig config) {
        this.priceAlerts = database.getPriceAlerts();
    }

    public void run() {
        // devo trovare il modo di mettermi in attesa su una variabile condizione o simili...
        // notify sul monitor di priceAlerts?? è possibile questa cosa?
    }
}
