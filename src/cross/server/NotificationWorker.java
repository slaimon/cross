package cross.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import cross.comm.notifications.ClosedTradesNotification;
import cross.comm.notifications.FailedOrdersNotification;
import cross.comm.notifications.Notification;
import cross.exceptions.UserNotFoundException;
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

    private void log(String username, Notification notification) {
        System.out.println("(" + username + ") << \"" + notification.getMessage() + "\"");
    }

    private void sendUDP(String username, String message) {
        InetAddress address = null;

        try {
            address = users.getAddress(username);
        } catch (UserNotFoundException e) {
            System.err.println("Cannot notify user " + username + ": user not found.");
            return;
        }

        if (address == null) {
            System.err.println("Cannot notify user " + username + ": unknown address.");
            return;
        }

        int port = config.getNotificationPort();
        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(
            buffer,
            buffer.length,
            address,
            port
        );
        System.out.println(username + " << \"" + message + "\"");

        try (DatagramSocket client = new DatagramSocket()) {
            client.send(packet);
        } catch (IOException e) {
            System.err.println("Cannot notify user " + username + ": could not send datagram.");
            return;
        }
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
            Notification notification = new ClosedTradesNotification(trades);
            log(name, notification);
            sendUDP(name, gson.toJson(notification));
        }
    }

    private void notifyFailed() {
        List<Order> orders = orderbook.pollFailedStopOrders();
        Map<String,List<Order>> nameOrdersMap = splitByUsername(orders);

        for (String name : nameOrdersMap.keySet()) {
            Notification notification = new FailedOrdersNotification(nameOrdersMap.get(name));
            log(name, notification);
            sendUDP(name, gson.toJson(notification));
        }
    }

    @Override
    public void run() {
        notifyFulfilled();
        notifyFailed();
    }
}
