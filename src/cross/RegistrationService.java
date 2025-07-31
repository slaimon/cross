package cross;

import java.rmi.RemoteException;

import cross.exceptions.AuthenticationException;
import cross.server.ServerState;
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
        users.createUser(username, password);
        System.out.println("New user registered: " + username);
        return true;
    }
}
