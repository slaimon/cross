package cross.server.orderbook.transactions;

import java.time.Instant;

public class FulfilledOrder extends Order {
    protected long timestamp;

    public FulfilledOrder(Order order, int size, int price) {
        super(
            order.getId(),
            order.getUsername(),
            order.getSide(),
            order.getType(),
            size,
            price
        );
        this.timestamp = Instant.now().getEpochSecond();
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return id + ": " + username + " "
            + ( side==OrderSide.ask ? "sold" : "bought" )
            + " " + size + "mBTC at $" + price/1000.0 + "/BTC";
    }
}
