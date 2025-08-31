package cross.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;

import cross.exceptions.UserNotFoundException;
import cross.server.orderbook.OrderBook;
import cross.transactions.FulfilledOrder;
import cross.transactions.Order;

public class NotificationWorker implements Runnable {
    private ServerConfig config;
    private UserBook users;
    private OrderBook orderbook;

    public NotificationWorker(ServerState database, ServerConfig config) {
        this.users = database.getUserBook();
        this.orderbook = database.getOrderBook();
        this.config = config;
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

        try (DatagramSocket client = new DatagramSocket()) {
            client.send(packet);
        } catch (IOException e) {
            System.err.println("Cannot notify user " + username + ": could not send datagram.");
            return;
        }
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
