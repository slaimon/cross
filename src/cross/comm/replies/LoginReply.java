package cross.comm.replies;

import java.util.Map;

public class LoginReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "credentials mismatch or invalid username",
        102, "user already logged in",
        103, "generic error"
        );
    }

    public LoginReply(String message) {
        super(message);
    }

    public LoginReply(int code) {
        super(code);
    }
}
