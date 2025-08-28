package cross.server;

import java.time.Instant;

public class User {
    private String username;
    private String hash;
    private String salt;
    private long joined;

    public User(String username, String hash, String salt) {
        this.username = username;
        this.hash = hash;
        this.salt = salt;
        this.joined = Instant.now().getEpochSecond();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return hash;
    }

    public String getSalt() {
        return salt;
    }

    public long getTimestamp() {
        return joined;
    }

    public void setPassword(String hash, String salt) {
        this.hash = hash;
        this.salt = salt;
    }
}
