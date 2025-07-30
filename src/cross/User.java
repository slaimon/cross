package cross;

public class User {
    private final String username;
    private final String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean testPassword(String password) {
        return this.password.equals(password);
    }

    public String getUsername() {
        return username;
    }
}
