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

public class TesterMain {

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
        String request = 
        "{\"values\":{\"username\":\"slaimon\",\"old_password\":\"ciao\",\"new_password\":\"pippo\"},\"operation\":\"updateCredentials\"}";
        RegistrationInterface server = null;
        String name = "localhost";
        int port = 666;

        try {
            server = connectToRegistrationService("RMICross", 12120);
        } catch (CommunicationException e) {
            e.printStackTrace();
            System.exit(1);
        }

        try {
            server.register("slaimon", "ciao");
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(2);
        }

        System.out.println("User registered");

        try (
            Socket socket = new Socket(InetAddress.getByName(name), port);
            PrintWriter writer = new PrintWriter
            (new BufferedWriter
                (new OutputStreamWriter(socket.getOutputStream(), "UTF-8"))
            );
            BufferedReader reader = new BufferedReader
                (new InputStreamReader(socket.getInputStream()));
        ){
            char[] dest = new char[100];
            writer.println(request);
            System.out.println("Request sent");
            reader.read(dest);
            System.out.println(dest.toString());
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(3);
        }

    }
}
