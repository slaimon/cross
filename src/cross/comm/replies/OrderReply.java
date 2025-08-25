package cross.comm.replies;

import cross.exceptions.OrderException;

/**
 * Rappresenta la risposta del server all'inoltro di un ordine di bid/ask da parte del client.
 * 
 * Contiene il codice identificativo dell'ordine ricevuto.
 */
public class OrderReply implements Reply {
    private int orderId = -1;

    public OrderReply(int orderId) {
        this.orderId = orderId;
    }

    /**
     * Restituisce l'ID dell'ordine contenuto nella risposta.
     * 
     * @throws OrderException se la risposta indica un errore.
     */
    public int getId()
        throws OrderException
    {
        if(this.isError())
            throw new OrderException();
        return orderId;
    }

    /**
     * Restituisce true sse la risposta indica che è avvenuto un errore.
     */
    public boolean isError() {
        return orderId < 0;
    }
}
