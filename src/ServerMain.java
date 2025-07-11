import cross.server.Server;

public class ServerMain {
    private static String serverName = "localhost";
    private static int serverPort = 666;
    
    private static String serviceName = "RMICross";
    private static int registryPort = 12120;

    public static void main(String[] args) {
        Server server = new Server(serverName, serverPort, serviceName, registryPort);
        server.run();
    }
}

