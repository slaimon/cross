package cross.replies;

import java.util.Map;
import java.util.Map.Entry;

public abstract class CommandReply implements Reply {
    protected int response;
    protected String errorMessage;

    protected abstract Map<String,Integer> getCodeMap();

    protected String fromCode(int code) {
        for (Entry<String,Integer> entry : getCodeMap().entrySet()) {
            if (entry.getValue() == code)
                return entry.getKey();
        }
        throw new IllegalArgumentException("The given code is not supported");
    }

    protected int fromMessage(String message) {
        Integer code = getCodeMap().get(message);
        if (code == null)
            throw new IllegalArgumentException("The given message is not supported");
        return code.intValue();
    }

    public CommandReply(int code) {
        this.response = code;
        this.errorMessage = this.fromCode(code);
    }

    public CommandReply(String message) {
        this.response = this.fromMessage(message);
        this.errorMessage = message;
    }

    public int getResponse() {
        return response;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
