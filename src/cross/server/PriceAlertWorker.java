package cross.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;

import com.google.gson.Gson;

import cross.comm.notifications.PriceAlert;
import cross.comm.notifications.PriceAlertSet;
import cross.server.orderbook.OrderBook;
import cross.transactions.OrderSide;

public class PriceAlertWorker implements Runnable {
    private PriceAlertSet priceAlerts;
    private OrderBook orderbook;
    private InetAddress multicastAddress;
    private int multicastPort;
    private Gson gson = new Gson();

    public PriceAlertWorker(ServerState database, ServerConfig config) {
        this.orderbook = database.getOrderBook();
        this.priceAlerts = database.getPriceAlerts();
        this.multicastPort = config.getMulticastPort();
        try {
            this.multicastAddress = InetAddress.getByName(config.getMulticastAddress());
        } catch (UnknownHostException e) {
            System.err.println("Error finding multicast address - price alert service unavailable");
            this.multicastAddress = null;
        }
    }

    private void sendMulticast(PriceAlert alert) {
        System.out.println("Multicast << \"" + alert.getMessage() + "\"");
        String message = gson.toJson(alert);

        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(
            buffer,
            buffer.length,
            multicastAddress,
            multicastPort
        );

        try (DatagramSocket client = new DatagramSocket()) {
            client.send(packet);
        } catch (IOException e) {
            System.err.println("Cannot notify multicast group: could not send datagram.");
            return;
        }
    }

    private void updatePrice(OrderSide side, boolean over, int current_price) {
        PriceAlert alert = new PriceAlert(side, over, current_price);
        if (priceAlerts.containsImplied(alert)) {
            sendMulticast(alert);
            priceAlerts.removeAllImplied(alert);
        }
    }

    public void run() {
        try {
            if (multicastAddress == null) {
                return;
            }
            while (true) {
                synchronized (priceAlerts) {
                    this.priceAlerts.wait();
                }

                int bidPrice, askPrice;
                synchronized (orderbook) {
                    askPrice = orderbook.getMarketPrice(OrderSide.ask);
                    bidPrice = orderbook.getMarketPrice(OrderSide.bid);
                }

                synchronized (priceAlerts) {
                    updatePrice(OrderSide.ask, true, askPrice);
                    updatePrice(OrderSide.ask, false, askPrice);
                    updatePrice(OrderSide.bid, true, bidPrice);
                    updatePrice(OrderSide.bid, false, bidPrice);
                }
            }
        } catch (InterruptedException e) {
            System.out.println("Shutting down Price Alert Worker");
            return;
        }
    }
}
