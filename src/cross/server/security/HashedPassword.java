package cross.server.security;

/**
 * Rappresenta i dati di una password offuscata tramite hashing
 */
public class HashedPassword {
    private String hash;
    private String salt;

    /**
     * Crea una nuova password offuscata.
     * Se la password è in chiaro, passa salt = "".
     * @param hash hash della password.
     * @param salt salt usato nello hash.
     */
    public HashedPassword(String hash, String salt) {
        this.hash = hash;
        this.salt = salt;
    }

    /**
     * @return hash di questa password offuscata.
     */
    public String getHash() {
        return hash;
    }

    /**
     * @return salt di questa password offuscata.
     */
    public String getSalt() {
        return salt;
    }

    @Override
    public boolean equals(Object x) {
        if(x instanceof HashedPassword) {
            HashedPassword x_ = (HashedPassword) x;
            return hash.equals(x_.getHash());
        }
        return false;
    }
}
