package cross.server;

public class ServerConfig {
    // RMI service
    private String RMIServiceName = "RMICross";
    private int RMIRegistryPort = 14012;
    // general service
    private String hostName = "localhost";
    private int acceptPort = 64666;
    // multicast
    private String multicastAddress = "239.0.0.0";
    private int multicastPort = 6502;
    // threadpool
    private int corePoolSize = 10;
    private int maxPoolSize = 10;
    // user session
    private int sessionTimeoutMinutes = 5;
    // security
    private boolean hashPasswords = true; 
    private int saltLength = 16;
    // server persistence
    private int persistenceDelayMinutes = 1;
    // trade notifications
    private int notificationPort = 8080;
    private int notificationDelaySeconds = 3;

    public String RMIServiceName() {
        return RMIServiceName;
    }

    public int RMIRegistryPort() {
        return RMIRegistryPort;
    }

    public String hostName() {
        return hostName;
    }

    public int acceptPort() {
        return acceptPort;
    }

    public String getMulticastAddress() {
        return multicastAddress;
    }

    public int getMulticastPort() {
        return multicastPort;
    }

    public int corePoolSize() {
        return corePoolSize;
    }

    public int maxPoolSize() {
        return maxPoolSize;
    }

    public int sessionTimeoutMinutes() {
        return sessionTimeoutMinutes;
    }

    public boolean hashPasswords() {
        return hashPasswords;
    }

    public int saltLength() {
        return saltLength;
    }

    public int persistenceDelayMinutes() {
        return persistenceDelayMinutes;
    }

    public int notificationDelaySeconds() {
        return notificationDelaySeconds;
    }

    public int getNotificationPort() {
        return notificationPort;
    }
}
