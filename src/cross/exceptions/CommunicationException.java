package cross.exceptions;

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