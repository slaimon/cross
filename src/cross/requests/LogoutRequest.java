package cross.requests;

public class LogoutRequest extends Request {
    private LogoutParams values;

    public LogoutRequest() {
        this.operation = RequestType.logout;
        this.values = null;
    }
}
