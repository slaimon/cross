package cross;

import java.rmi.RemoteException;

import cross.exceptions.AuthenticationException;
import cross.server.ServerState;

public class RegistrationService implements RegistrationInterface {
    ServerState database;

    public RegistrationService(ServerState database) {
        this.database = database;
    }

    @Override
    public boolean register(String username, String password) 
        throws  RemoteException,
                AuthenticationException
    {
        database.createUser(username, password);
        return true;
    }
}
