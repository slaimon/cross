package cross.comm.replies;

import java.util.Map;

public class PriceAlertReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "user not logged in",
        102, "generic error"
        );
    }

    public PriceAlertReply(String message) {
        super(message);
    }

    public PriceAlertReply(int code) {
        super(code);
    }
}
