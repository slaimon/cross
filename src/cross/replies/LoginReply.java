package cross.replies;

import java.util.Map;

public class LoginReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "invalid password",
        102, "username not available",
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
