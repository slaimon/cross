import cross.client.Client;

public class ClientMain {
    public static int port = 12120;
    public static String serviceName = "RMICross";

    public static void main (String[] args) {
        Client client = new Client();
        client.run(port, serviceName);
    }
}
