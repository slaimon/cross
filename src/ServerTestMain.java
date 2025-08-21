import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.RegistrationInterface;
import cross.exceptions.CommunicationException;

public class ServerTestMain {
    private static String username = "slaimon";
    private static String old_password = "password temporanea";
    private static String new_password = "pippo";
    private static String hostname = "localhost";
    private static int port = 666;

    private static RegistrationInterface connectToRegistrationService(String serviceName, int registryPort)
        throws CommunicationException
    {
        RegistrationInterface server;
        try {
            Registry registry = LocateRegistry.getRegistry(registryPort);
            server = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            throw new CommunicationException("Failed to connect to registration service", e);
        }

        return server;
    }
    public static void main (String[] args) {
        String request_update = 
            "{\"values\":{\"username\":\"" + username +
            "\",\"old_password\":\"" + old_password +
            "\",\"new_password\":\"" + new_password +
            "\"},\"operation\":\"updateCredentials\"}";
        String request_login =
            "{\"values\":{\"username\":\"" + username +
            "\",\"password\":\"" + new_password +
            "\"},\"operation\":\"login\"}";
        RegistrationInterface server = null;

        try {
            server = connectToRegistrationService("RMICross", 12120);
        } catch (CommunicationException e) {
            e.printStackTrace();
            System.exit(-1);
        }

        try {
            server.register(username, old_password);
            System.out.println("User registered");
        } catch (Exception e) {
            System.err.printf("Registration failed: %s\n", e.getMessage());
        }

        try (
            Socket socket = new Socket(InetAddress.getByName(hostname), port);
            PrintWriter writer = new PrintWriter
            (new BufferedWriter
                (new OutputStreamWriter(socket.getOutputStream(), "UTF-8")),true
            );
            BufferedReader reader = new BufferedReader
                (new InputStreamReader(socket.getInputStream()));
        ){
            writer.println(request_update);
            System.out.println("Password update request sent");
            String reply = reader.readLine();
            System.out.println(reply);
        } catch (IOException e) {
            System.err.printf("Password update failed: %s\n", e.getMessage());
        }

        try(
            Socket socket = new Socket(InetAddress.getByName(hostname), port);
            PrintWriter writer = new PrintWriter
            (new BufferedWriter
                (new OutputStreamWriter(socket.getOutputStream(), "UTF-8")),true
            );
            BufferedReader reader = new BufferedReader
                (new InputStreamReader(socket.getInputStream()));
        ){
            writer.println(request_login);
            System.out.println("Login request sent");
            String reply = reader.readLine();
            System.out.println(reply);
        } catch (IOException e) {
            System.err.printf("Login failed: %s\n", e.getMessage());
        }
    }
}
