package cross.server.security;

public class HashedPassword {
    private String hash;
    private String salt;

    public HashedPassword(String hash, String salt) {
        this.hash = hash;
        this.salt = salt;
    }

    public String getHash() {
        return hash;
    }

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
