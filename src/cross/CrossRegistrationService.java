package cross;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

public class CrossRegistrationService implements CrossRegistrationInterface {
    Map<String, String> userPasswords;
    Set<String> onlineUsers;

    public CrossRegistrationService() {
        this.userPasswords = new ConcurrentHashMap<>();
        this.onlineUsers = Collections.newSetFromMap(new ConcurrentHashMap<>());
    }

    @Override
    public boolean register(String username, String password) 
        throws  RemoteException,
                InvalidUsernameException
    {
        String result = this.userPasswords.putIfAbsent(username, password);
        if(result != null) {
            throw new InvalidUsernameException("extant username");
        }

        return true;
    }
}
