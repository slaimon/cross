package cross.requests;

public class LoginParams implements RequestParams {
    String username;
    String password;

    public LoginParams(String username, String password) {
        this.username = username;
        this.password = password;
    }
}