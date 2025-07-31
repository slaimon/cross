package cross.exceptions;

/**
 * Una CommunicationException segnala un problema relativo alla comunicazione
 * tra client e server.
 */
public class CommunicationException extends Exception {

    public CommunicationException() {
        super();
    }

    public CommunicationException(String s) {
        super(s);
    }

    public CommunicationException(String s, Throwable cause) {
        super(s, cause);
    }

}