package cross.requests;

public class LogoutRequest extends Request {
    static class LogoutParams {} 
    private LogoutParams values;

    public LogoutRequest() {
        this.operation = RequestType.logout;
        this.values = new LogoutParams();
    }

    public LogoutParams getParams() {
        return values;
    }
}
