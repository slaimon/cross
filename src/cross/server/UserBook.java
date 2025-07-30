package cross.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cross.User;
import cross.exceptions.AuthenticationException;

public class UserBook {
    private Map<String, User> users;

    public UserBook() {
        users = new ConcurrentHashMap<>();
    }

    public User getUser(String username)
        throws AuthenticationException
    {
        User user = users.get(username);
        if (user == null)
            throw new AuthenticationException("No such username");
        return user;
    }

    public void createUser(String username, String password)
        throws AuthenticationException
    {
        User result = users.putIfAbsent(username, new User(username, password));
        if(result != null) {
            throw new AuthenticationException("Extant username");
        }
    }

    public void setNewPassword(String username, String old_password, String new_password)
        throws AuthenticationException
    {
        User user = users.get(username);
        if (user == null) {
            throw new AuthenticationException("No such username");
        }
        if (!user.testPassword(old_password)) {
            throw new AuthenticationException("Incorrect password");
        }
        users.put(username, new User(username, new_password));
    }
}
