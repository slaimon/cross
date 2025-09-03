package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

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

    protected Notification getNotification(DatagramPacket packet) {
        String jsonString = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
        return gson.fromJson(jsonString, Notification.class);    
    }

    public void listen() {
        try (DatagramSocket server = new DatagramSocket(port)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            server.receive(packet);
            Notification notification = getNotification(packet);
            queue.add(notification.getMessage());
        } catch (IOException e) {
            fatalError(e.getMessage());
        }
    }
}
