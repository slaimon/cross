package cross.replies;

import java.util.Map;

public class LoginReply extends CommandReply {
    @Override
    protected Map<String,Integer> getCodeMap() {
        return Map.of(
        "OK", 100,
        "invalid password", 101,
        "username not available", 102,
        "generic error", 103
    );
    }

    public LoginReply(String message) {
        super(message);
    }

    public LoginReply(int code) {
        super(code);
    }
}
