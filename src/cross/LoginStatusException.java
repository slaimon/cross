package cross;

public class LoginStatusException extends Exception{
        
    public LoginStatusException(){
        super();
    }

    public LoginStatusException(String s){
        super(s);
    }
}