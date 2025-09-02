package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import cross.comm.notifications.Notification;
import cross.comm.notifications.NotificationDeserializer;
import cross.comm.notifications.PriceAlert;
import cross.server.orderbook.PriceAlertSet;

public class NotificationListener implements Runnable {
    private static int BUFFER_SIZE = 1024;
    ConcurrentLinkedQueue<String> queue;
    private Gson gson =
        new GsonBuilder()
        .registerTypeAdapter(Notification.class, new NotificationDeserializer())
        .create();
    private int port;
    private PriceAlertSet expectedAlerts;

    public NotificationListener(
        int listenPort, 
        ConcurrentLinkedQueue<String> notificationQueue,
        PriceAlertSet expectedAlerts)
    {
        this.port = listenPort;
        this.queue = notificationQueue;
        this.expectedAlerts = expectedAlerts;
    }

    private Notification getNotification(DatagramPacket packet) {
        String jsonString = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
        return gson.fromJson(jsonString, Notification.class);    
    }

    public void run() {
        try (DatagramSocket server = new DatagramSocket(port)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            server.receive(packet);
            Notification notification = getNotification(packet);
            
            if (notification instanceof PriceAlert) {
                PriceAlert alert = (PriceAlert) notification;
                synchronized (expectedAlerts) {
                    if (expectedAlerts.containsImplied(alert)) {
                        expectedAlerts.removeAllImplied(alert);
                    } else {
                        return;  // scarta i priceAlert a cui non sono interessato
                    }
                }
            }
            queue.add(notification.getMessage());
        } catch (IOException e) {
            queue.add("Notification service has encountered an error: " + e.getMessage() + "\n"
                + "Notifications will be turned off.");
        }
    }
}
