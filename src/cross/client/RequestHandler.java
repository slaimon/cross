package cross.client;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.RegistrationInterface;
import cross.exceptions.InvalidUsernameException;
import cross.requests.*;

import com.google.gson.Gson;

public class RequestHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;

    private String serverName;
    private int serverPort;

    private Socket socket = null;
    private PrintWriter out = null;

    private Gson gson;

    private void checkIfConnected() {
        if (socket == null || out == null) {
            throw new IllegalStateException("Connection is not established.");
        }
    }

    private void connectToRegistrationService(String serviceName, int registryPort) {
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registrationServer = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            System.err.printf("Failed to connect to registration service: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    private void connectToServer(String serverName, int serverPort) 
        throws IOException
    {
        this.socket = new Socket(InetAddress.getByName(serverName), serverPort);
        this.out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),"UTF-8")),true);
    }

    private void sendRequest(Request request, PrintWriter out)
        throws IOException
    {
        checkIfConnected();
        String jsonRequest = gson.toJson(request);
        out.println(jsonRequest);
    }


    public void register(String username, String password)
        throws  InvalidUsernameException
    {
        try {
            this.registrationServer.register(username, password);
        } catch (RemoteException e) {
            System.err.printf("Failed to reach the registration service: %s\n", e.getMessage());
        }
    }

    public void login(String username, String password)
        throws IOException
    {
        connectToServer(serverName, serverPort);
        sendRequest(new LoginRequest(username, password), out);
    }

    public RequestHandler(String serverName, int serverPort, String registrationServiceName, int registryPort) {
        this.serverName = serverName;
        this.serverPort = serverPort;
        this.gson = new Gson();
        connectToRegistrationService(registrationServiceName, registryPort);
    }

    public void closeConnection() {
        try {
            if (out != null) {
                out.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.printf("Error closing connection: %s\n", e.getMessage());
        }
    }
}
