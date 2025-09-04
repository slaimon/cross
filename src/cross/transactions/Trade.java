package cross.transactions;

import java.time.Instant;

/** Un Trade rappresenta una transazione conclusa.
 */
public class Trade extends Transaction {
    protected long timestamp;

    /**
     * Costruttore utile a creare transazioni fittizie (dummy) da usare negli algoritmi.
     */
    public Trade(int id, long timestamp) {
        this.id = id;
        this.timestamp = timestamp;
    }

    /**
     * Crea un Trade per annotare una transazione appena finalizzata.
     */
    public Trade(int id, OrderSide side, OrderType type, int size, int price) {
        this.id = id;
        this.side = side;
        this.orderType = type;
        this.size = size;
        this.price = price;
        // il timestamp indica il momento dell'evasione dell'ordine,
        // NON al momento della sua ricezione
        this.timestamp = Instant.now().getEpochSecond();
    }

    /**
     * Anonimizza un ordine evaso di recente per aggiungerlo allo storico
     */
    public Trade(FulfilledOrder order) {
        this.id = order.getId();
        this.side = order.getSide();
        this.orderType = order.getType();
        this.size = order.getSize();
        this.price = order.getPrice();
        this.timestamp = order.getTimestamp();
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String toString() {
        return id + ": "
            + ( side==OrderSide.ask ? "sold" : "bought" )
            + " " + size + "mBTC at $" + price/1000.0 + "/BTC";
    }
}
