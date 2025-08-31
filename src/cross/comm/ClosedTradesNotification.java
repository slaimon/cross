package cross.comm;

import java.util.List;
import cross.transactions.Trade;

public class ClosedTradesNotification extends Notification {
    List<Trade> trades;

    public ClosedTradesNotification(List<Trade> trades) {
        this.notification = "closedTrades";
        this.trades = trades;
    }

    public List<Trade> getClosedTrades() {
        return trades;
    }
}
