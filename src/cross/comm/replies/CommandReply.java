package cross.comm.replies;

import java.util.Map;
import java.util.Map.Entry;

/**
 * Classe astratta che rappresenta la risposta del server a un comando da parte del client.
 * 
 * Un comando è qualsiasi richiesta che non inserisce nuovi ordini nell'order book e
 * necessita soltanto di una conferma di avvenuta ricezione ed esecuzione (ad esempio:
 * login, logout, modifica credenziali).
 * 
 * Ciascuna CommandReply contiene un codice di risposta e una sua traduzione in stringa.
 * Le sottoclassi definiscono la mappa che contiene i codici e le relative traduzioni.
 */
public abstract class CommandReply implements Reply {
    protected int response;
    protected String errorMessage;
    public static int OK = 100;

    protected abstract Map<Integer,String> getCodeMap();

    protected String fromCode(int code) {
        String message = getCodeMap().get(code);
        if (message == null)
            throw new IllegalArgumentException("The given code is not supported");
        return message;
    }

    protected int fromMessage(String message) {
        for (Entry<Integer,String> entry : getCodeMap().entrySet()) {
            if (entry.getValue().equals(message))
                return entry.getKey();
        }
        throw new IllegalArgumentException("The given message is not supported");
    }

    public CommandReply(int code) {
        this.response = code;
        this.errorMessage = this.fromCode(code);
    }

    public CommandReply(String message) {
        this.response = this.fromMessage(message);
        this.errorMessage = message;
    }

    public int getResponseCode() {
        return response;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
