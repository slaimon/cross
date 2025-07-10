package cross.client;

import java.io.IOException;
import java.io.PrintWriter;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.RegistrationInterface;
import cross.InvalidUsernameException;
import cross.requests.*;

import com.google.gson.Gson;

public class RequestHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;

    private int requestPort;

    private void connectToRegistrationService(String serviceName, int registryPort) {
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registrationServer = (RegistrationInterface) registry.lookup(serviceName);
        } catch (Exception e){
            System.err.printf("Error: %s\n", e.getMessage());
            System.exit(1);
        }
    }

    private void sendRequest(Request request, PrintWriter out)
        throws IOException
    {
        Gson gson = new Gson();
        String jsonRequest = gson.toJson(request);
        out.println(jsonRequest);
    }

    public void register(String username, String password)
        throws  InvalidUsernameException,
                RemoteException
    {
        this.registrationServer.register(username, password);
    }

    public RequestHandler(int requestPort, String serviceName, int registryPort) {
        this.requestPort = requestPort;
        connectToRegistrationService(serviceName, registryPort);
    }
}
