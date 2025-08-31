package cross.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class NotificationListener implements Runnable {
    private static int BUFFER_SIZE = 2048;
    private int port;

    public NotificationListener(int listenPort) {
        this.port = listenPort;
    }

    public void run() {
        try (DatagramSocket server = new DatagramSocket(port)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            server.receive(packet);

            System.out.println(new String(packet.getData(), StandardCharsets.UTF_8));
        } catch (SocketException e) {
            // TODO
        } catch (IOException e) {
            // TODO
        }
    }
}
