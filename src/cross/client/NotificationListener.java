package cross.client;

import java.net.DatagramPacket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import cross.comm.notifications.Notification;
import cross.comm.notifications.NotificationDeserializer;

public abstract class NotificationListener implements Runnable {
    ConcurrentLinkedQueue<String> queue;
    protected Gson gson =
        new GsonBuilder()
        .registerTypeAdapter(Notification.class, new NotificationDeserializer())
        .create();
    protected int port;
    protected boolean quit = false;

    public NotificationListener(int listenPort,ConcurrentLinkedQueue<String> notificationQueue)
    {
        this.port = listenPort;
        this.queue = notificationQueue;
    }

    protected Notification getNotification(DatagramPacket packet) {
        String jsonString = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
        return gson.fromJson(jsonString, Notification.class);    
    }

    protected void fatalError(String msg) {
        queue.add(name() + " service has encountered an error: " + msg + "\n"
                + name() + " will be turned off.");
        this.quit = true;
    }

    protected abstract void listen();
    protected abstract String name();

    public void run() {
        while(!quit) {
            listen();
        }
    }
}
