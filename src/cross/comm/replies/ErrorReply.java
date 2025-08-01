package cross.comm.replies;

public class ErrorReply implements Reply {
    private String errorMessage;

    public ErrorReply(String message) {
        this.errorMessage = message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
