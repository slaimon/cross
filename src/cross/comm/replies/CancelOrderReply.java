package cross.comm.replies;

import java.util.Map;

public class CancelOrderReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "generic error"
        );
    }

    public CancelOrderReply(String message) {
        super(message);
    }

    public CancelOrderReply(int code) {
        super(code);
    }
}
