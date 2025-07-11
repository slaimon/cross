package cross.exceptions;

public class InvalidUsernameException extends Exception {
        
    public InvalidUsernameException(){
        super();
    }

    public InvalidUsernameException(String s){
        super(s);
    }
}