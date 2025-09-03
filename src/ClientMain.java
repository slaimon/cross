import cross.client.Client;

public class ClientMain {
    public static String serverName = "localhost";
    public static int serverPort = 64666;

    public static String serviceName = "RMICross";
    public static int registryPort = 14012;

    public static void main (String[] args) {
        Client client = new Client(serverName, serverPort, serviceName, registryPort);
        client.run();
    }
}
