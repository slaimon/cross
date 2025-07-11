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
import cross.exceptions.CommunicationException;
import cross.exceptions.AuthenticationException;
import cross.requests.*;

import com.google.gson.Gson;

public class RequestHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;

    private String serverName;
    private int serverPort;

    private Socket socket = null;
    private PrintWriter out = null;
    private boolean isLoggedIn = false;

    private Gson gson;

    private void checkIfConnected() {
        if (!isLoggedIn) {
            throw new IllegalStateException("Connection is not established.");
        }
    }

    private void connectToRegistrationService(String serviceName, int registryPort)
        throws CommunicationException
    {
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registrationServer = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            throw new CommunicationException("Failed to connect to registration service", e);
        }
    }

    private void connectToServer(String serverName, int serverPort) 
        throws CommunicationException
    {
        try {
            this.socket = new Socket(InetAddress.getByName(serverName), serverPort);
            this.out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),"UTF-8")),true);
        } catch (IOException e) {
            throw new CommunicationException("Failed to connect to server", e);
        }
    }

    private void sendRequest(Request request, PrintWriter out) {
        checkIfConnected();
        String jsonRequest = gson.toJson(request);
        out.println(jsonRequest);
    }


    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public void register(String username, String password)
        throws  AuthenticationException,
                CommunicationException
    {
        try {
            this.registrationServer.register(username, password);
        } catch (RemoteException e) {
            throw new CommunicationException("Failed to reach the registration service", e);
        }
    }

    public void updateCredentials(String username, String old_password, String new_password)
        throws  AuthenticationException,
                CommunicationException
    {
        if (!isLoggedIn)
            throw new AuthenticationException("you are not logged in");
        
        sendRequest(new UpdateCredentialsRequest(username, old_password, new_password), out);
    }

    public void login(String username, String password)
        throws CommunicationException
    {
        if (!this.isLoggedIn) {
            connectToServer(serverName, serverPort);
            isLoggedIn = true;
        }
        sendRequest(new LoginRequest(username, password), out);
    }

    public void logout()
        throws  IOException,
                CommunicationException
    {
        if (this.isLoggedIn) {
            sendRequest(new LogoutRequest(), out);
            closeConnection();
            this.isLoggedIn = false;
        }
        else throw new IllegalStateException("Trying to log out while already logged out");
    }

    public RequestHandler(String serverName, int serverPort, String registrationServiceName, int registryPort)
        throws CommunicationException
    {
        this.serverName = serverName;
        this.serverPort = serverPort;
        this.gson = new Gson();
        connectToRegistrationService(registrationServiceName, registryPort);
    }

    public void closeConnection()
        throws IOException
    {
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
