package cross;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class Client {

    private String currentUsername = null;
    private Registry r = null;
    private CrossInterface server = null;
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

        login <username> <password> : log in using credentials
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
            registerOK = this.server.register(username, password);
        } catch (AuthenticationException e) {
            System.err.printf("Error: %s\n", e.getMessage());
        } catch (RemoteException e){
            System.err.printf("Error: %s\n", e.getMessage());
        }

        if(registerOK) {
            System.out.println("Succesfully registered - you can now log in");
        }
    }

    private void updateCredentials(String[] tokens)
        throws IllegalArgumentException
    {
        checkArguments(tokens, 3);
        String username = tokens[1];
        String oldPassword = tokens[2];
        String newPassword = tokens[3];

        boolean updateOK = false;
        try {
            updateOK = this.server.updateCredentials(username, oldPassword, newPassword);
        } catch (AuthenticationException e) {
            System.err.printf("Invalid credentials: %s\n", e.getMessage());
        } catch (LoginStatusException e) {
            System.err.printf("Not allowed: %s\n", e.getMessage());
        } catch (IllegalArgumentException | RemoteException e) {
            System.err.printf("Error: %s\n", e.getMessage());
        }

        if(updateOK) {
            System.out.println("Credentials successfully updated.");
        }
    }

    private void login(String[] tokens)
        throws IllegalArgumentException
    {
        checkArguments(tokens, 2);
        String username = tokens[1];
        String password = tokens[2];

        boolean loginOK = false;
        try {
            loginOK = this.server.login(username, password);
        } catch (AuthenticationException e){
            System.err.printf("Invalid login: %s\n", e.getMessage());
        } catch (LoginStatusException e) {
            System.err.printf("Not allowed: %s\n", e.getMessage());
        } catch (RemoteException e){
            System.err.printf("Error: %s\n", e.getMessage());
        }
        if(loginOK) {
            this.currentUsername = username;
            System.out.println("Succesfully logged in");
        }
    }

    private void logout() {
        boolean logoutOK = false;
        try {
            if(this.currentUsername == null) {
                System.err.println("You are not logged in");
                return;
            }

            logoutOK = this.server.logout(this.currentUsername);
        } catch (LoginStatusException | RemoteException e){
            System.err.printf("Error: %s\n", e.getMessage());
        }

        if(logoutOK) {
            this.currentUsername = null;
            System.out.println("Succesfully logged out");
        }
    }

    private void quit() {
        if(this.currentUsername != null) {
            this.logout();
        }
        this.shouldQuit = true;
    }

    private void executeCommand(String command) {
        command = command.trim();
        if (command.length() == 0)
            return;
        try {
            String[] tokens = command.split("\\s+");
        
            String op = tokens[0];
            switch(op){
                case "login" -> {
                    login(tokens);
                }
                case "updateCredentials" -> {
                    updateCredentials(tokens);
                }
                case "register" -> {
                    register(tokens);
                }
                case "logout" -> {
                    logout();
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
        } catch (IllegalArgumentException e) {
            System.err.printf("Error: %s\n", e.getMessage());
        }
    }

    public void run(int port, String serviceName) {
        try {
            r = LocateRegistry.getRegistry(port);
            server = (CrossInterface) r.lookup(serviceName);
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
