package cross.exceptions;

import cross.replies.CommandReply;
import cross.replies.ErrorReply;

public class ErrorReplyException extends Exception {
        
    public ErrorReplyException(ErrorReply reply) {
        super("Server response: " + reply.getErrorMessage());
    }

    public ErrorReplyException(CommandReply reply) {
        super("Server response: " + reply.getResponseCode() + " - " + reply.getErrorMessage());
    }
}