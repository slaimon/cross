package cross.server;

import java.net.InetAddress;
import java.time.Instant;

public class User {
    private String username;
    private String hash;
    private String salt;
    private long joined;
    private InetAddress address = null;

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

    public InetAddress getAddress() {
        return address;
    }

    public void setPassword(String hash, String salt) {
        this.hash = hash;
        this.salt = salt;
    }

    public void setAddress(InetAddress address)
    {
        this.address = address;
    }
}
