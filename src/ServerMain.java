import cross.server.Server;

public class ServerMain {

    public static void main(String[] args) {
        Server server = new Server("../serverconfig.json");
        server.run();
    }
}

