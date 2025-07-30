package cross.server;

public class ServerState {
    private UserBook users;
    
    public ServerState(ServerConfig config) {
        this.users = new UserBook(config);
    }

    public UserBook getUserBook() {
        return users;
    }
}
