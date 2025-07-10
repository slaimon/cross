import cross.server.Server;

public class ServerMain {
    public static int registryPort = 12120;
    public static String serviceName = "RMICross";

    public static void main(String[] args) {
        Server server = new Server(0, serviceName, registryPort);
        server.run();
    }
}

