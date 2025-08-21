package cross.exceptions;

public class EmptyOrderBookException extends Exception {
    public EmptyOrderBookException(String s) {
        super(s);
    }

    public EmptyOrderBookException() {
        super();
    }
}
