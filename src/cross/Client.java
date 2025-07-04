package cross;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class Client {

    private String currentUsername = null;
    private Registry r = null;
    private CrossRegistrationInterface registrationServer = null;
    private boolean shouldQuit = false;

    private static void printGreeting() {
        System.out.print("""

        -----------------------------------------------
                      Welcome to CROSS!
        Type \"help\" for a list of available commands.
        -----------------------------------------------

        """);
    }

    private static void printUsage() {
        System.out.print("""
        register <username> <password> : register with new credentials
        login <username> <password> : log in using your credentials
        logout : log out
        help | -h | --help : print this message
        exit | quit : log out and quit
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

    private void register(String[] tokens)
        throws IllegalArgumentException
    {
        checkArguments(tokens, 2);
        String username = tokens[1];
        String password = tokens[2];

        boolean registerOK = false;
        try {
            registerOK = this.registrationServer.register(username, password);
        } catch (InvalidUsernameException | RemoteException e) {
            System.err.printf("Error: %s\n", e.getMessage());
        }

        if(registerOK) {
            System.out.println("Succesfully registered - you can now log in");
        }
    }

    private void quit() {
        if(this.currentUsername != null) {
            //this.logout();
        }
        this.shouldQuit = true;
    }

    private void executeCommand(String command) {
        command = command.trim();
        if (command.length() == 0)
            return;
            String[] tokens = command.split("\\s+");
        
        String op = tokens[0];
        switch(op) {
            case "login" -> {
                //login(tokens);
            }
            case "updateCredentials" -> {
                //updateCredentials(tokens);
            }
            case "register" -> {
                register(tokens);
            }
            case "logout" -> {
                //logout();
            }
            case "exit", "quit" -> {
                quit();
            }
            case "help", "-h", "--help" -> {
                printUsage();
            }
            default -> {
                System.out.printf("Error: Unrecognized operation \"%s\"\n", op);
            }
        }
    }

    public void run(int port, String serviceName) {
        try {
            r = LocateRegistry.getRegistry(port);
            registrationServer = (CrossRegistrationInterface) r.lookup(serviceName);
        } catch (Exception e){
            System.err.printf("Error: %s\n", e.getMessage());
            System.exit(1);
        }

        printGreeting();
        try (Scanner in = new Scanner(System.in))
        {
            in.useDelimiter("\n");
            while(!this.shouldQuit) {
                System.out.print("> ");
                executeCommand(in.next());
            }
        }
    }
}
