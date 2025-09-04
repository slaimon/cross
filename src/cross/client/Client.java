package cross.client;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.ConcurrentLinkedQueue;

import cross.comm.notifications.PriceAlert;
import cross.history.TradeDay;
import cross.server.orderbook.PriceAlertSet;
import cross.transactions.OrderSide;
import cross.transactions.OrderType;

public class Client {
    private ClientConfig config;

    private CommandHandler commandHandler = null;
    private boolean shouldQuit = false;

    private MulticastNotificationListener multicastListener;
    private ConcurrentLinkedQueue<String> notifications = new ConcurrentLinkedQueue<>();
    private PriceAlertSet expectedAlerts = new PriceAlertSet();

    private static DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MM-yyyy");

    // funzione da registrare come Shutdown Hook
    private Thread shutdown = new Thread(() -> {
        if (commandHandler != null)
            quit();
    });

    public Client(ClientConfig config) {
        this.config = config;
        this.multicastListener =
            new MulticastNotificationListener(
                config.multicastAddress(),
                config.multicastPort(),
                notifications,
                expectedAlerts);
        
        Thread multicastListenerThread = new Thread(multicastListener);
        multicastListenerThread.start();

        Thread unicastListenerThread = new Thread(
            new UnicastNotificationListener(config.unicastPort(), notifications)
        );
        unicastListenerThread.setDaemon(true);
        unicastListenerThread.start();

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
        [ ACCOUNT MANAGEMENT ]

            register  <username>  <password>  :
                Register with new credentials.
            update  <username>  <current_password>  <new_password>  :
                Update credentials.
            login  <username>  <password>  :
                Log in using your credentials.
            logout  :
                Log out.
        
        [ FINANCE ]
            
        IMPORTANT: in the following commands, price fields should always
        be expressed in thousandths, e.g.: "order buy 150 10000" means:
        "buy 150mBTC at a unit price of $10.00/BTC".
        
            alert  <buy | sell>  <over | under>  <price>  :
                Receive an alert when the buy/sell price is over/under
                a certain threshold.
            order  <buy | sell>  <quantity>  <price>  :
                Place an order to buy or sell bitcoin.
                Insert "market" as the price to place a market order.
            stop  <buy | sell>  <quantity>  <price>  :
                Place a stop order to buy or sell bitcoin
            cancel  <ID>  :
                Cancel the order with the given ID
            history  <month>  :
                Get the price history for the given month.
                Format date as MM-YYYY.

        [ OTHER ]
        
            help  :
                Print this message.
            exit | quit  :
                Log out and quit
        """);
    }

    // Controlla che il numero di argomenti forniti sia corretto.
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
        if(commandHandler.isLoggedIn()) {
            logout();
        }
        this.shouldQuit = true;
        multicastListener.shutdown();
    }

    private void executeCommand(String command)
        throws  IllegalArgumentException
    {
        command = command.trim().toLowerCase();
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
                    } else if (tokens[3].equals("market")) {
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

                    this.commandHandler.setPriceAlert(side, over, price);
                    expectedAlerts.add(new PriceAlert(side, over, price));
                } catch (Exception e) {
                    System.err.printf("Error: %s\n", e.getMessage());
                    return;
                }

                System.out.println("The alert was set successfully");
            }
            case "history" -> {
                checkArguments(tokens, 1);

                YearMonth month;
                List<TradeDay> days;
                try {
                    month = YearMonth.parse(tokens[1], monthFormat);
                    days = this.commandHandler.getPriceHistory(month);
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                    return;
                }

                System.out.println("Trade history for " + month.format(monthFormat) + ":");
                for (TradeDay day : days) {
                    System.out.println(day);
                }
            }
            case "logout" -> {
                checkArguments(tokens, 0);
                logout();
                System.out.println("You are now logged out");
            }
            case "exit", "quit" -> {
                checkArguments(tokens, 0);
                quit();
            }
            case "help" -> {
                printUsage();
            }
            default -> {
                System.out.printf("Error: unrecognized command \"%s\"\n", op);
            }
        }
    }

    private void checkNotifications() {
        while (!notifications.isEmpty()) {
            System.out.println("New notification:");
            System.out.print(notifications.poll());
        }
    }

    public void run() {
        Runtime.getRuntime().addShutdownHook(shutdown);
        commandHandler = new CommandHandler(config);

        printGreeting();

        Scanner inputScanner = new Scanner(System.in);
        inputScanner.useDelimiter("\n");
        
        while(!this.shouldQuit) {
            checkNotifications();
            if (commandHandler.isLoggedIn())
                System.out.print(commandHandler.getUsername()+" > ");
            else
                System.out.print("> ");
            try {
                executeCommand(inputScanner.next());
            } catch (IllegalArgumentException e) {
                System.out.printf("Error: %s\n", e.getMessage());
            } catch (NoSuchElementException e) {
                break;
            }
        }
        
        inputScanner.close();
    }
}
