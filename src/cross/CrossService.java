package cross;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

public class CrossService implements CrossInterface {
    Map<String, String> userPasswords;
    Set<String> onlineUsers;

    public CrossService() {
        this.userPasswords = new ConcurrentHashMap<>();
        this.onlineUsers = Collections.newSetFromMap(new ConcurrentHashMap<>());
    }

    @Override
    public boolean register(String username, String password) 
        throws  RemoteException,
                AuthenticationException
    {
        String result = this.userPasswords.putIfAbsent(username, password);
        if(result != null) {
            throw new AuthenticationException("extant username");
        }

        return true;
    }

    @Override
    public boolean updateCredentials(String username, String oldPassword, String newPassword)
        throws  RemoteException,
                AuthenticationException,
                LoginStatusException,
                IllegalArgumentException
    {
        if(this.onlineUsers.contains(username)) {
            throw new LoginStatusException("action requires logout");
        }
        if(!this.userPasswords.containsKey(username)) {
            throw new AuthenticationException("invalid username");
        }
        if(!this.userPasswords.get(username).equals(oldPassword)) {
            throw new AuthenticationException("invalid password");
        }
        if(oldPassword.equals(newPassword)) {
            throw new IllegalArgumentException("new password is the same as the old password");
        }

        boolean success = false;
        try {
            success = this.userPasswords.replace(username, oldPassword, newPassword);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return success;
    }

    @Override
    public boolean login(String username, String password) 
        throws  RemoteException,
                LoginStatusException,
                AuthenticationException
    {
        if(this.onlineUsers.contains(username)) {
            throw new LoginStatusException("user already logged in");
        }
        if(!this.userPasswords.containsKey(username)) {
            throw new AuthenticationException("invalid username");
        }
        if(!this.userPasswords.get(username).equals(password)) {
            throw new AuthenticationException("invalid password");
        }

        this.onlineUsers.add(username);

        return true;
    }

    @Override
    public boolean logout(String username) 
        throws  RemoteException,
                LoginStatusException
    {
        if(!this.onlineUsers.contains(username)) {
            throw new LoginStatusException("user is not logged in");
        }

        this.onlineUsers.remove(username);

        return true;
    }
}
