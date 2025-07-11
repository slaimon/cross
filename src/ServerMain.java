import cross.server.Server;

public class ServerMain {
    private static int serverPort = 666;

    private static String serviceName = "RMICross";
    private static int registryPort = 12120;

    public static void main(String[] args) {
        Server server = new Server(serverPort, serviceName, registryPort);
        server.run();
    }
}

