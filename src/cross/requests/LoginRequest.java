package cross.requests;

public class LoginRequest extends Request{
	private LoginParams values;
    
    public LoginRequest(String username, String password) {
    	this.operation = RequestType.login;
    	this.values = new LoginParams(username, password);
    }
    
    public String getUsername() {
    	return values.username;
    }
    
    public boolean testPassword(String password) {
        return values.password.equals(password);
    }
}