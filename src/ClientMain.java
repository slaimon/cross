import java.io.IOException;

import com.google.gson.JsonSyntaxException;

import cross.Persistence;
import cross.client.Client;
import cross.client.ClientConfig;

public class ClientMain {
    private static ClientConfig loadConfig(String filename) {
        try {
            System.out.printf("Loading configuration from %s\n", filename);
            return Persistence.loadObject(filename, ClientConfig.class);
        } catch (IOException | JsonSyntaxException e) {
            System.err.printf("WARNING: Failed to load configuration file %s\n", filename);
            System.err.println(e.getMessage());
            System.err.println("Falling back to default settings");

            ClientConfig config = new ClientConfig();
            try {
                Persistence.saveObject(filename, config);
            } catch (IOException e1) {
                System.err.printf("Failed to save default settings to file %s\n", filename);
                System.err.println(e1.getMessage());
            }
            return config;
        }
    }


    public static void main (String[] args) {
        ClientConfig config = loadConfig("../client-config.json");
        Client client = new Client(config);
        client.run();
    }
}
