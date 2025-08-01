package cross.comm.requests;

public class LogoutRequest extends Request {
    protected RequestParams values;

    public LogoutRequest() {
        this.operation = RequestType.logout;
        this.values = new RequestParams();
    }
}
