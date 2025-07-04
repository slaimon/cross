import cross.server.Server;

public class ServerMain {
    public static int port = 12120;
    public static String serviceName = "RMICross";

    private static void printWarning() {
        System.out.printf("""
        Warning: unrecognized parameters. The correct usage is:
            ServerMain [port:int] [serviceName:string]
        Using default parameter values.
        """);
    }

    public static void main (String[] args) {
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                printWarning();
            }
        }
        else if (args.length == 2) {
            try {
                port = Integer.parseInt(args[0]);
                serviceName = args[1];
            } catch (NumberFormatException e) {
                printWarning();
            }
        }

        Server server = new Server();
        server.run(port, serviceName);
    }
}

