package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.JsonSyntaxException;

import cross.comm.notifications.Notification;

public class UnicastNotificationListener extends NotificationListener {
    private static int BUFFER_SIZE = 1024;
    protected String name() {
        return "Trade updates";
    }

    public UnicastNotificationListener(
        int listenPort, 
        ConcurrentLinkedQueue<String> notificationQueue)
    {
        super(listenPort, notificationQueue);
    }

    public void listen() {
        try (DatagramSocket server = new DatagramSocket(port)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            server.receive(packet);
            try {
                Notification notification = getNotification(packet);
                queue.add(notification.getMessage());
            } catch (JsonSyntaxException e) {
                // pacchetto malformato oppure non una notifica, ignora
            }
        } catch (IOException e) {
            fatalError(e.getMessage());
        }
    }
}
