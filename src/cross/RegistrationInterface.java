package cross;

import java.rmi.Remote;
import java.rmi.RemoteException;

import cross.exceptions.InvalidUsernameException;

/**
 * Interfaccia del servizio di registrazione a Cross.
 * */
public interface RegistrationInterface extends Remote {

    /**
     * Registrazione a CROSS. Lo username dell’utente deve essere univoco.
     * @throws InvalidUsernameException se lo username è già in uso.
     * @return true sse la registrazione è andata a buon fine.
     */
    public boolean register(String username, String password)
        throws  RemoteException,
                InvalidUsernameException;
}
