package cross.exceptions;

/**
 * Una AuthenticationException segnala un problema relativo alle credenziali
 * fornite dall'utente, oppure al suo stato di autenticazione.
 */
public class AuthenticationException extends Exception {
        
    public AuthenticationException(){
        super();
    }

    public AuthenticationException(String s){
        super(s);
    }
}