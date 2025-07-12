package cross.replies;

import java.util.Map;

public class LogoutReply extends CommandReply {
    @Override
    protected Map<String,Integer> getCodeMap() {
        return Map.of(
        "OK", 100,
        "user not logged in or generic error", 101
    );
    }

    public LogoutReply(String message) {
        super(message);
    }

    public LogoutReply(int code) {
        super(code);
    }
}
