package cross.server;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import com.google.common.hash.Hashing;

public class PasswordHasher {
    private static char[] characters = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
    private SecureRandom generator;
    private int minSaltLength, maxSaltLength;

    public PasswordHasher(int minSaltLength, int maxSaltLength) {
        this.minSaltLength = minSaltLength;
        this.maxSaltLength = maxSaltLength;
        this.generator = new SecureRandom();
    }

    public String newSalt() {
        int len = generator.nextInt(minSaltLength, maxSaltLength+1);
        char[] salt = new char[len];
        for (int i = 0; i < len; ++i) {
            salt[i] = characters[generator.nextInt(characters.length)];
        }
        return String.valueOf(salt);
    }

    public HashedPassword hash(String password, String salt) {
        return new HashedPassword(
            Hashing.sha256()
                .hashString(salt+password,StandardCharsets.UTF_8)
                .toString(),
            salt
        );
    }
}
