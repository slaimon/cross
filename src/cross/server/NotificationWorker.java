package cross.server;

import java.util.List;

import cross.server.orderbook.OrderBook;
import cross.transactions.FulfilledOrder;
import cross.transactions.Order;

public class NotificationWorker implements Runnable {
    private UserBook users;
    private OrderBook orderbook;

    public NotificationWorker(ServerState database) {
        this.users = database.getUserBook();
        this.orderbook = database.getOrderBook();
    }

    private void notifyFulfilled() {
        List<FulfilledOrder> orders = orderbook.pollRecentTrades();
        for (FulfilledOrder order : orders) {
            System.out.println("Done> " + order.toString());
        }
    }

    private void notifyFailed() {
        List<Order> orders = orderbook.pollFailedStopOrders();
        for (Order order : orders) {
            System.out.println("Failed> " + order.toString());
        }
    }

    @Override
    public void run() {
        notifyFulfilled();
        notifyFailed();
    }
}
