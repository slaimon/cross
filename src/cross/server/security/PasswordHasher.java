package cross.server.security;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import com.google.common.hash.Hashing;

/**
 * Un PasswordHasher si occupa di produrre hash SHA-256 delle password.
 * 
 */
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

    private HashedPassword hash(String password, String salt) {
        if (salt.length() == 0) {
            // se il salt è una stringa vuota, allora la password va lasciata in chiaro
            return new HashedPassword(password, "");
        }
        
        return new HashedPassword(
            Hashing.sha256()
                .hashString(salt+password,StandardCharsets.UTF_8)
                .toString(),
            salt
        );
    }

    public String newSalt() {
        char[] salt = new char[saltLength];
        for (int i = 0; i < saltLength; ++i) {
            salt[i] = characters[generator.nextInt(characters.length)];
        }
        return String.valueOf(salt);
    }

    public boolean compare(HashedPassword x, String password) {
        String hash = x.getHash();
        if (hash.length() == 0) {
            return hash.equals(password);
        }
        return hash(password, x.getSalt()).getHash().equals(hash);
    }

    public HashedPassword hash(String password) {
        return hash(password, newSalt());
    }

    public boolean isActive() {
        return active;
    }
}
