package cross.replies;

import java.util.Map;

public class UpdateCredentialsReply extends CommandReply {
    @Override
    protected Map<String,Integer> getCodeMap() {
        return Map.of(
        "OK", 100,
        "invalid new password", 101,
        "credentials mismatch or invalid username", 102,
        "new password equal to old password", 103,
        "user currently logged in", 104,
        "generic error", 105
    );
    }
 
    UpdateCredentialsReply(int code) {
        super(code);
    }

    UpdateCredentialsReply(String message) {
        super(message);
    }
}
