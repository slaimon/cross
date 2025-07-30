package cross.server;

public class ServerConfig {
    // RMI service config
    private String serviceName = "RMICross";
    private int registryPort = 12120;
    // TCP service config
    private String hostName = "localhost";
    private int acceptPort = 666;
    // threadpool config
    private int corePoolSize = 10;
    private int maxPoolSize = 10;
    // user session config
    private int sessionTimeoutMinutes = 5;
    // security config
    private int minSaltLength = 5;
    private int maxSaltLength = 10;
    // server persistence config
    private int persistenceDelayMinutes = 1;
    private String databaseFile = "../database.json";

    public String serviceName() {
        return serviceName;
    }

    public int registryPort() {
        return registryPort;
    }

    public String hostName() {
        return hostName;
    }

    public int acceptPort() {
        return acceptPort;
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

    public int minSaltLength() {
        return minSaltLength;
    }

    public int maxSaltLength() {
        return maxSaltLength;
    }

    public int persistenceDelayMinutes() {
        return persistenceDelayMinutes;
    }

    public String databaseFile() {
        return databaseFile;
    }
}
