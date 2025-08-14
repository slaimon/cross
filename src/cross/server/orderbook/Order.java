package cross.server.orderbook;

/**
 * Un Order rappresenta una richiesta di transazione effettuata da un utente.
 */
public class Order extends Transaction {
    private String username;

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