package cross.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket client;
    
    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            while (true) {
                String request = null;
                synchronized (in) {
                    request = in.readLine();
                }
                if (request == null) {
                    return;
                }
                System.out.println(request);
            }
        } catch (IOException e) {
            System.err.printf("Failed to open input stream: %s\n", e.getMessage());
        }
    }
}
