package cross.requests;

public class LoginRequest extends Request {
    class LoginParams extends RequestParams {
        String username;
        String password;

        public LoginParams(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }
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