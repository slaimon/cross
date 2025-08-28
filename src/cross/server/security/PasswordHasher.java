package cross.server.security;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import com.google.common.hash.Hashing;

/**
 * Un PasswordHasher si occupa di produrre hash "salati" delle password.
 * Offre metodi sia per produrre hash che per validare password.
 * Può essere sia attivo (produrre password offuscate) oppure disattivato
 * (in tal caso produce password in chiaro con salt posto uguale a null).
 */
public class PasswordHasher {
    private static char[] characters = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
    private SecureRandom generator;
    private int saltLength;
    private boolean active;

    /**
     * Crea un nuovo PasswordHasher.
     * @param active se true utilizza SHA-256, altrimenti lascia le password in chiaro.
     * @param saltLength lunghezza del salt.
     */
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

    /**
     * Confronta una password in chiaro con una password offuscata `x`.
     * @param x password offuscata.
     * @param password password in chiaro
     * @return true sse la password in chiaro è corretta.
     */
    public boolean validate(HashedPassword x, String password) {
        String hash = x.getHash();
        String salt = x.getSalt();
        if (salt == null) {
            return hash.equals(password);
        }
        return hash(password, salt).getHash().equals(hash);
    }

    /**
     * Produce lo hash della password usando un nuovo salt casuale.
     * @param password la password da offuscare.
     * @return password offuscata.
     */
    public HashedPassword hash(String password) {
        return hash(password, newSalt());
    }

    /**
     * @return true sse questo hasher è attivo.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Produce lo hash della password usando il salt dato.
     * @param password la password da offuscare.
     * @param salt il salt da utilizzare.
     * @return password offuscata.
     */
    private HashedPassword hash(String password, String salt) {
        if (salt == null) {
            // se il salt è null, allora la password va lasciata in chiaro
            return new HashedPassword(password, null);
        }
        
        return new HashedPassword(
            Hashing.sha256()
                .hashString(salt+password,StandardCharsets.UTF_8)
                .toString(),
            salt
        );
    }

    /**
     * Produce un nuovo salt.
     * @return una stringa casuale di lunghezza prefissata se questo hasher è attivo,
     * altrimenti restituisce `null`.
     */
    private String newSalt() {
        if (!this.active) {
            return null;
        }
        char[] salt = new char[saltLength];
        for (int i = 0; i < saltLength; ++i) {
            salt[i] = characters[generator.nextInt(characters.length)];
        }
        return String.valueOf(salt);
    }
}
