package cross.server;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import com.google.common.hash.Hashing;

public class PasswordHasher {
    private static char[] characters = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
    private SecureRandom generator;
    private int saltLength;
    private boolean active;

    public PasswordHasher(boolean active, int saltLength) {
        this.active = active;
        if (active) {
            this.saltLength = saltLength;
            this.generator = new SecureRandom();
        }
        else {
            this.saltLength = 0;
            this.generator = null;
        }
    }

    public String newSalt() {
        char[] salt = new char[saltLength];
        for (int i = 0; i < saltLength; ++i) {
            salt[i] = characters[generator.nextInt(characters.length)];
        }
        return String.valueOf(salt);
    }

    public HashedPassword hash(String password, String salt) {
        if (salt.length() == 0) {
            // se il salt è una stringa vuota, allora la password è in chiaro
            return new HashedPassword(password, "");
        }
        if (!active)
            return new HashedPassword(password, "");
        
        return new HashedPassword(
            Hashing.sha256()
                .hashString(salt+password,StandardCharsets.UTF_8)
                .toString(),
            salt
        );
    }

    public boolean isActive() {
        return active;
    }
}
