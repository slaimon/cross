package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.JsonSyntaxException;

import cross.comm.notifications.Notification;
import cross.comm.notifications.PriceAlert;
import cross.comm.notifications.PriceAlertSet;

public class MulticastNotificationListener extends NotificationListener {
    private static int BUFFER_SIZE = 256;

    private PriceAlertSet expectedAlerts;
    private MulticastSocket socket = null;
    private InetAddress address = null;

    InetSocketAddress group = null;
    NetworkInterface nif = null;

    /**
     * Crea un Listener che si iscrive al gruppo multicast specificato e attende aggiornamenti di prezzo.
     * Tutti gli aggiornamenti che non fanno parte dell'insieme di interesse fornito vengono scartati.
     * Invece le notifiche a cui l'utente è interessato vengono aggiunte alla coda.
     * 
     * @param multicastAddress indirizzo del gruppo multicast.
     * @param multicastPort porta su cui ricevere gli aggiornamenti.
     * @param notificationQueue coda in cui verranno aggiunte le notifiche.
     * @param expectedAlerts insieme di aggiornamenti a cui l'utente è interessato.
     */
    public MulticastNotificationListener(
        String multicastAddress,
        int multicastPort,
        ConcurrentLinkedQueue<String> notificationQueue,
        PriceAlertSet expectedAlerts)
    {
        super(multicastPort, notificationQueue);
        this.expectedAlerts = expectedAlerts;

        try {
            this.address = InetAddress.getByName(multicastAddress); 
            this.socket = new MulticastSocket(port);
        } catch (IOException e) {
            setInactive(e.getMessage());
            return;
        }
        joinGroup();
    }

    private void setInactive(String msg) {
        queue.add("Error joining multicast group: " + msg);
        this.quit = true;
    }
    
    private void joinGroup() {        
        try {
            group = new InetSocketAddress(address, port);
            nif = NetworkInterface.getByInetAddress(
                InetAddress.getLoopbackAddress()
            );
            socket.joinGroup(group, nif);
        } catch (IOException e) {
            setInactive(e.getMessage());
            return;
        }
    }

    private void leaveGroup() {
        try {
            socket.leaveGroup(group, nif);
        } catch (IOException e) {
            System.err.println("Error leaving multicast group: " + e.getMessage());
        }
    }

    /**
     * Lascia il gruppo multicast e termina il Listener
     */
    public void shutdown() {
        if (socket != null) {
            leaveGroup();
        }
        this.quit = true;
    }

    private void handleNotification(Notification notification) {
        if (notification instanceof PriceAlert) {
            PriceAlert alert = (PriceAlert) notification;
            synchronized (expectedAlerts) {
                if (expectedAlerts.containsImplied(alert)) {
                    expectedAlerts.removeAllImplied(alert);
                    queue.add(alert.getMessage());
                } else {
                    return; // scarta i priceAlert a cui non sono interessato
                }
            }
        }
    }

    @Override
    protected String name() {
        return "Price alerts";
    }

    @Override
    public void listen() {
        if (quit) {
            return;
        }
        try {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            try {
                Notification notification = getNotification(packet);
                handleNotification(notification);
            } catch (JsonSyntaxException e) {
                // pacchetto malformato oppure non una notifica, ignora
            }
        } catch (IOException e) {
            fatalError(e.getMessage());
            leaveGroup();
        }
    }
}
