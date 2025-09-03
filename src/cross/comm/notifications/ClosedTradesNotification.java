package cross.comm.notifications;

import java.util.List;
import cross.transactions.Trade;

public class ClosedTradesNotification extends Notification {
    List<Trade> trades;

    public ClosedTradesNotification(List<Trade> trades) {
        this.notification = NotificationType.closedTrades;
        this.trades = trades;
    }

    public List<Trade> getClosedTrades() {
        return trades;
    }

    public String getMessage() {
        String msg = "Trades Completed!\n";
        for (Trade trade : trades) {
            msg = msg + "ID " + trade.getId() + " | "
                + (trade.isAsk() ? "SOLD" : "BOUGHT") + " "
                + trade.getSize() + "mBTC at " + trade.getPrice() + "$/BTC "
                + "(" + (trade.isAsk() ? "+" : "-")
                + trade.getSize()*trade.getPrice()/1000.0 + "$" + ")"
                + "\n";
        }
        return msg;
    }
}
