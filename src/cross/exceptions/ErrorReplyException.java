package cross.exceptions;

import cross.comm.replies.CommandReply;
import cross.comm.replies.ErrorReply;

/**
 * Una ErrorReplyException segnala che il client ha ricevuto dal server
 * una risposta contenente un codice di errore.
 */
public class ErrorReplyException extends Exception {

    public ErrorReplyException(String msg) {
        super(msg);
    }
        
    public ErrorReplyException(ErrorReply reply) {
        super("Server response: " + reply.getErrorMessage());
    }

    public ErrorReplyException(CommandReply reply) {
        super("Server response: " + reply.getResponseCode() + " - " + reply.getErrorMessage());
    }
}