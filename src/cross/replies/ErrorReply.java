package cross.replies;

public class ErrorReply implements Reply {
    private String message;

    public ErrorReply(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
