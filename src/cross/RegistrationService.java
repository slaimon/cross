package cross;

import java.rmi.RemoteException;
import java.util.Map;

import cross.exceptions.AuthenticationException;

public class RegistrationService implements RegistrationInterface {
    Map<String, User> users;

    public RegistrationService(Map<String, User> users) {
        this.users = users;
    }

    @Override
    public boolean register(String username, String password) 
        throws  RemoteException,
                AuthenticationException
    {
        User result = this.users.putIfAbsent(username, new User(username, password));
        if(result != null) {
            throw new AuthenticationException("extant username");
        }

        return true;
    }
}
