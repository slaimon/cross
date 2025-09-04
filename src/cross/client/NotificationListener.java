package cross.client;

import java.net.DatagramPacket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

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

    /**
     * Crea un Listener che attende notifiche sulla porta specificata e le inserisce nella coda.
     * @param listenPort porta su cui ricevere le notifiche.
     * @param notificationQueue coda in cui aggiungere le notifiche ricevute.
     */
    public NotificationListener(int listenPort,ConcurrentLinkedQueue<String> notificationQueue)
    {
        this.port = listenPort;
        this.queue = notificationQueue;
    }

    /**
     * Converte un datagramma UDP in oggetto di tipo Notifica.
     * @param packet datagramma ricevuto.
     * @return notifica rappresentata dal datagramma.
     * @throws JsonSyntaxException se il datagramma non è una notifica ben formata.
     */
    protected Notification getNotification(DatagramPacket packet)
        throws JsonSyntaxException
    {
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
