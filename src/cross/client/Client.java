package cross.client;

import java.util.Scanner;
import java.util.concurrent.ConcurrentLinkedQueue;

import cross.transactions.OrderSide;
import cross.transactions.OrderType;

public class Client {
    private String serviceName;
    private int registryPort;
    private String serverName;
    private int serverPort;

    private CommandHandler commandHandler = null;
    private boolean shouldQuit = false;

    private ConcurrentLinkedQueue<String> notifications = new ConcurrentLinkedQueue<>();

    public Client(String serverName, int serverPort, String serviceName, int registryPort) {
        this.serverName = serverName;
        this.serverPort = serverPort;
        this.serviceName = serviceName;
        this.registryPort = registryPort;
        new Thread(new NotificationListener(8080, notifications)).start();
    }

    private static void printGreeting() {
        System.out.print("""

        ---------------------------------------------
                      Welcome to CROSS!
        Type \"help\" for a list of available commands.
        ---------------------------------------------

        """);
    }

    private static void printUsage() {
        System.out.print("""
            register <username> <password> :
                register with new credentials
            update <username> <current_password> <new_password> :
                update credentials
            login <username> <password> :
                log in using your credentials
            order <buy | sell> <quantity> <price> :
                place an order to buy or sell bitcoin
                insert "market" as the price to place a market order
            stop <buy | sell> <quantity> <price> :
                place a stop order to buy or sell bitcoin
            logout :
                log out
            help :
                print this message
            exit | quit :
                log out and quit
        """);
    }

    private void checkArguments(String[] tokens, int arity) 
        throws IllegalArgumentException
    {
        if(tokens.length < arity+1) {
            throw new IllegalArgumentException("not enough arguments given");
        }
        if(tokens.length > arity+1) {
            throw new IllegalArgumentException("too many arguments given");
        }
    }

    private void logout() {
        if (!this.commandHandler.isLoggedIn()) {
            System.err.printf("Error: you are not logged in\n");
            return;
        }
        try {
            this.commandHandler.logout();
        } catch (Exception e) {
            System.err.printf("Error: %s\n", e.getMessage());
        }
    }

    private void quit() {
        if(this.commandHandler.isLoggedIn()) {
            this.logout();
        }
        this.shouldQuit = true;
    }

    private void executeCommand(String command)
        throws  IllegalArgumentException
    {
        command = command.trim();
        if (command.length() == 0)
            return;
            String[] tokens = command.split("\\s+");
        
        String op = tokens[0];
        switch(op) {
            case "login" -> {
                checkArguments(tokens, 2);

                try {
                    this.commandHandler.login(tokens[1], tokens[2]);
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.println("Successfully logged in!");
            }
            case "update" -> {
                checkArguments(tokens, 3);

                try {
                    this.commandHandler.updateCredentials(tokens[1], tokens[2], tokens[3]);
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.println("Your password has been changed");
            }
            case "register" -> {
                checkArguments(tokens, 2);

                try {
                    this.commandHandler.register(tokens[1], tokens[2]);
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.println("Succesfully registered - you can now log in");
            }
            case "order", "stop" -> {
                /* I comandi possono essere in queste forme:
                * - order [STRING "buy"/"sell"] [INT size] [INT price/STRING "Market"]
                * - stop [STRING "buy"/"sell"] [INT size] [INT stop_price]
                * invece di "buy" va bene anche Buy, BUY, bid, etc...
                * per es.:
                * order buy 100 Market
                * order ask 60 110500
                * stop bid 500 120410
                */
                checkArguments(tokens, 3);

                int orderId = -1;
                try {
                    OrderType type;
                    int price;
                    if (op.equals("stop")) {
                        type = OrderType.stop;
                        price = Integer.valueOf(tokens[3]);
                    } else if (tokens[3].toLowerCase().equals("market")) {
                        type = OrderType.market;
                        price = -1;
                    } else {
                        type = OrderType.limit;
                        price = Integer.valueOf(tokens[3]);
                    }
                    orderId = this.commandHandler.order(
                        type,
                        OrderSide.fromString(tokens[1]),
                        Integer.valueOf(tokens[2]),
                        price);
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.printf("Order placed! Order ID: %d\n", orderId);
            }
            case "logout" -> {
                logout();
            }
            case "exit", "quit" -> {
                quit();
            }
            case "help" -> {
                printUsage();
            }
            default -> {
                System.out.printf("Error: unrecognized operation \"%s\"\n", op);
            }
        }
    }

    private void checkNotifications() {
        while (!notifications.isEmpty()) {
            System.out.println("----------------");
            System.out.print(notifications.poll());
        }
    }

    public void run() {
        commandHandler =
            new CommandHandler(this.serverName, this.serverPort, this.serviceName, this.registryPort);

        printGreeting();

        Scanner inputScanner = new Scanner(System.in);
        inputScanner.useDelimiter("\n");
        
        while(!this.shouldQuit) {
            checkNotifications();
            System.out.print("> ");
            try {
                executeCommand(inputScanner.next());
            } catch (IllegalArgumentException e) {
                System.out.printf("Error: %s\n", e.getMessage());
            }
        }
        
        inputScanner.close();
    }
}
