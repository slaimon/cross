import cross.client.Client;

public class ClientMain {
    public static int requestPort = 0;
    public static int registryPort = 12120;
    public static String serviceName = "RMICross";

    public static void main (String[] args) {
        Client client = new Client(requestPort, serviceName, registryPort);
        client.run();
    }
}
