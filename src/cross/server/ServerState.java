package cross.server;

public class ServerState {
    private UserBook userbook;
    
    public ServerState(ServerConfig config) {
        this.userbook = new UserBook(config);
    }

    public UserBook getUserBook() {
        return userbook;
    }
}
