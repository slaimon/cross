package cross.comm.replies;

import java.util.Map;

public class UpdateCredentialsReply extends CommandReply {
    @Override
    protected Map<Integer,String> getCodeMap() {
        return Map.of(
        100, "OK",
        101, "invalid new password",
        102, "credentials mismatch or invalid username",
        103, "new password equal to old password",
        104, "user currently logged in",
        105, "generic error"
        );
    }
 
    public UpdateCredentialsReply(int code) {
        super(code);
    }

    public UpdateCredentialsReply(String message) {
        super(message);
    }
}
