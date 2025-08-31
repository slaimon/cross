package cross;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.rmi.RemoteException;
import java.rmi.server.RemoteServer;

import cross.exceptions.AuthenticationException;
import cross.server.ServerState;
import cross.server.User;
import cross.server.UserBook;

public class RegistrationService implements RegistrationInterface {
    private UserBook users;

    public RegistrationService(ServerState database) {
        this.users = database.getUserBook();
    }

    @Override
    public boolean register(String username, String password) 
        throws  RemoteException,
                AuthenticationException
    {
        String address = null;
        try {
            address = RemoteServer.getClientHost();
        } catch (Exception e) {
            // Could not get client host, but continue registration
        }

        User user = users.createUser(username, password);
        System.out.println("New user registered: " + username + " " + address);

        if (address != null) {
            try {
                user.setAddress(InetAddress.getByName(address));
            } catch (UnknownHostException e) {
                System.err.println("Unable to resolve user's address");
            }
        }

        return true;
    }
}
