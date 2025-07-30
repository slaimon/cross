package cross;

public class User {
    private String username;
    private String password;
    private boolean isLoggedOn;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.isLoggedOn = false;
    }

    public boolean testPassword(String password) {
        return this.password.equals(password);
    }

    public String getUsername() {
        return username;
    }

    public boolean isLoggedOn() {
        return isLoggedOn;
    }
}
