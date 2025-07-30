package cross.server;

public class ServerState {
    private UserBook users;
    
    public ServerState() {
        this.users = new UserBook();
    }

    public UserBook getUserBook() {
        return users;
    }
}
