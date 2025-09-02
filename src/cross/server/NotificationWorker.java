package cross.server;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import cross.comm.notifications.ClosedTradesNotification;
import cross.comm.notifications.FailedOrdersNotification;
import cross.exceptions.CommunicationException;
import cross.server.orderbook.OrderBook;
import cross.transactions.FulfilledOrder;
import cross.transactions.Order;
import cross.transactions.Trade;

public class NotificationWorker implements Runnable {
    private ServerConfig config;
    private UserBook users;
    private OrderBook orderbook;
    private Gson gson = new Gson();

    public NotificationWorker(ServerState database, ServerConfig config) {
        this.users = database.getUserBook();
        this.orderbook = database.getOrderBook();
        this.config = config;
    }

    /**
     * Partiziona una lista di ordini tra gli utenti che li hanno effettuati.
     * @param orders lista di ordini o sottoclasse di Order.
     * @return una mappa che abbina a ogni nome utente la lista degli ordini che gli appartengono.
     */
    private <T extends Order> Map<String, List<T>> splitByUsername(List<T> orders) {
        Map<String, List<T>> map = new HashMap<>();
        for (T order : orders) {
            if (!map.containsKey(order.getUsername())) {
                map.put(order.getUsername(), new LinkedList<>());
            }
            map.get(order.getUsername()).add(order);
        }
        return map;
    }

    private void notifyFulfilled() {
        List<FulfilledOrder> orders = orderbook.pollRecentTrades();
        Map<String,List<FulfilledOrder>> nameTradesMap = splitByUsername(orders);

        for (String name : nameTradesMap.keySet()) {
            // devo convertire gli Order in Trade
            List<Trade> trades = new LinkedList<>(); 
            for (FulfilledOrder fo : nameTradesMap.get(name)) {
                trades.add(new Trade(fo));
            }
            try {
                users.sendUDP(
                    name,
                    gson.toJson(new ClosedTradesNotification(trades))
                );
            } catch (CommunicationException e) {
                System.err.println("Notification error: " + e.getMessage());
            }
        }
    }

    private void notifyFailed() {
        List<Order> orders = orderbook.pollFailedStopOrders();
        Map<String,List<Order>> nameOrdersMap = splitByUsername(orders);

        for (String name : nameOrdersMap.keySet()) {
            try {
                users.sendUDP(
                    name,
                    gson.toJson(new FailedOrdersNotification(nameOrdersMap.get(name)))
                );
            } catch (CommunicationException e) {
                System.err.println("Notification error: " + e.getMessage());
            }
        }
    }

    @Override
    public void run() {
        notifyFulfilled();
        notifyFailed();
    }
}
