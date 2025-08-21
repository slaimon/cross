package cross.server.orderbook.transactions;

/**
 * Un Order rappresenta una richiesta di transazione effettuata da un utente.
 */
public class Order extends Transaction {
    protected String username;

    /**
     * Crea un nuovo Order con i parametri forniti.
     */
    public Order(int id, String username, OrderSide side, OrderType type, int size, int price) {
        this.id = id;
        this.username = username;
        this.side = side;
        this.orderType = type;
        this.size = size;
        this.price = price;
    }

    public String getUsername() {
        return username;
    }

    public void setSize(int newSize) {
        this.size = newSize;
    }

    /**
     * Restituisce true sse l'ordine può essere soddisfatto al livello
     * di prezzo fornito. Per esempio, un ordine buy@100 è compatibile
     * con un prezzo di 95, ma non un ordine sell@100. Invece un market
     * order è sempre compatibile con qualsiasi prezzo, come anche uno
     * stop order.
     * @param price prezzo con cui verificare la compatibilità.
     * @return true sse l'ordine è compatibile con il prezzo.
     */
    public boolean isCompatibleWith(int price) {
        if ((isLimit() && isBid() && price > this.price) ||
            (isLimit() && isAsk() && price < this.price))
                return false;
        
        return true;
    }

    @Override
    public String toString() {
        return id + ":"
                + username + ":"
                + ( orderType==OrderType.stop ? "stop-" : "" )
                + ( side==OrderSide.ask ? "sell" : "buy" )
                + "(" + size + "@"
                + ( orderType==OrderType.market ? "market" : price ) + ")";
    }
}