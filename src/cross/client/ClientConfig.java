package cross.client;

public class ClientConfig {
    // RMI service address
    private String RMIServiceName = "RMICross";
    private int RMIRegistryPort = 14012;
    // server address
    private String serverAddress = "localhost";
    private int serverPort = 64666;
    // multicast notifications
    private String multicastAddress = "239.0.0.0";
    private int multicastPort = 6502;
    // unicast notifications
    private int unicastPort = 8080;

    public String RMIServiceName() {
        return RMIServiceName;
    }
    public int RMIRegistryPort() {
        return RMIRegistryPort;
    }

    public String serverAddress() {
        return serverAddress;
    }
    public int serverPort() {
        return serverPort;
    }

    public String multicastAddress() {
        return multicastAddress;
    }
    public int multicastPort() {
        return multicastPort;
    }

    public int unicastPort() {
        return unicastPort;
    }
}
