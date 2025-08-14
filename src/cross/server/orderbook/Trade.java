package cross.server.orderbook;

import java.time.Instant;

/** Un Trade rappresenta una transazione conclusa.
 */
public class Trade extends Transaction {
    protected long timestamp;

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

    public long getTimestamp() {
        return timestamp;
    }
}
