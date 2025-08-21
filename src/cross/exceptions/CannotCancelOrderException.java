package cross.exceptions;

public class CannotCancelOrderException extends Exception {
    public CannotCancelOrderException() {
        super();
    }

    public CannotCancelOrderException(String s) {
        super(s);
    }
}
