package cross.comm.replies;

import java.util.Map;

public class LogoutReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "user not logged in or generic error"
        );
    }

    public LogoutReply(String message) {
        super(message);
    }

    public LogoutReply(int code) {
        super(code);
    }
}
