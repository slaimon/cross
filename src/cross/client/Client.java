package cross.client;

import java.util.Scanner;
import java.util.concurrent.ConcurrentLinkedQueue;

import cross.comm.notifications.PriceAlert;
import cross.server.orderbook.PriceAlertSet;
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
    private PriceAlertSet expectedAlerts = new PriceAlertSet();

    public Client(String serverName, int serverPort, String serviceName, int registryPort) {
        this.serverName = serverName;
        this.serverPort = serverPort;
        this.serviceName = serviceName;
        this.registryPort = registryPort;

        Thread uniListener = new Thread(
            new UnicastNotificationListener(8080, notifications)
        );
        uniListener.setDaemon(true);
        uniListener.start();

        Thread multiListener = new Thread(
            new MulticastNotificationListener(
                "239.0.0.0",
                6502,
                notifications,
                expectedAlerts)
        );
        multiListener.setDaemon(true);
        multiListener.start();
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
            alert <buy | sell> <over | under> <price>:
                receive an alert when the buy/sell price is over/under
                a certain threshold
            order <buy | sell> <quantity> <price> :
                place an order to buy or sell bitcoin
                insert "market" as the price to place a market order
            stop <buy | sell> <quantity> <price> :
                place a stop order to buy or sell bitcoin
            cancel <ID> :
                cancel the order with the given ID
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
            case "cancel" -> {
                checkArguments(tokens, 1);
                int id;

                try {
                    id = Integer.valueOf(tokens[1]);
                    this.commandHandler.cancelOrder(id);
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.printf("Order %d cancelled\n", id);
            }
            case "alert" -> {
                checkArguments(tokens, 3);

                tokens[2] = tokens[2].toLowerCase();
                if (!tokens[2].equals("over") &&
                    !tokens[2].equals("under"))
                {
                    System.err.println("Error: invalid option \""+tokens[2]+"\"");
                    return;
                }

                try {
                    OrderSide side = OrderSide.fromString(tokens[1]);
                    boolean over = tokens[2].equals("over");
                    int price = Integer.valueOf(tokens[3]);

                    this.commandHandler.alert(side, over, price);
                    expectedAlerts.add(new PriceAlert(side, over, price));
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.println("The alert was set successfully");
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
