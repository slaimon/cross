package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.concurrent.ConcurrentLinkedQueue;

import cross.comm.notifications.Notification;
import cross.comm.notifications.PriceAlert;
import cross.server.orderbook.PriceAlertSet;

public class MulticastNotificationListener extends NotificationListener {
    private static int BUFFER_SIZE = 256;
    protected String name() {
        return "Price alerts";
    }

    private PriceAlertSet expectedAlerts;
    private MulticastSocket socket;
    private InetAddress address;

    InetSocketAddress group;
    NetworkInterface nif;
    
    private void setInactive(String msg) {
        queue.add("Error joining multicast group: " + msg);
        this.quit = true;
    }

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

    public void listen() {
        if (quit) {
            return;
        }
        try (MulticastSocket server = new MulticastSocket(port)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            server.receive(packet);
            Notification notification = getNotification(packet);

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
        } catch (IOException e) {
            fatalError(e.getMessage());
            leaveGroup();
        }
    }
}
