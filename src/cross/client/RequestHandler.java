package cross.client;

import java.io.IOException;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import cross.Message;
import cross.MessageHandler;
import cross.RegistrationInterface;
import cross.exceptions.CommunicationException;
import cross.exceptions.AuthenticationException;
import cross.requests.*;

public class RequestHandler extends MessageHandler {
    private Registry registry;
    private RegistrationInterface registrationServer;
    private boolean isLoggedIn = false;

    private void assertLoggedIn() {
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

    @Override
    protected void send(Message request) {
        assertLoggedIn();
        String jsonRequest = gson.toJson(request);
        this.out.println(jsonRequest);
    }


    public RequestHandler(String name, int port, String registrationServiceName, int registryPort)
        throws CommunicationException
    {
        super(name, port);
        connectToRegistrationService(registrationServiceName, registryPort);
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
        
        this.send(new UpdateCredentialsRequest(username, old_password, new_password));
    }

    public void login(String username, String password)
        throws CommunicationException
    {
        if (!isLoggedIn) {
            connect(name, port);
            isLoggedIn = true;
        }
        send(new LoginRequest(username, password));
    }

    public void logout()
        throws  IOException,
                CommunicationException
    {
        if (isLoggedIn) {
            send(new LogoutRequest());
            disconnect();
            isLoggedIn = false;
        }
        else throw new IllegalStateException("Trying to log out while already logged out");
    }
}
