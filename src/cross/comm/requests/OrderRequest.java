package cross.comm.requests;

import cross.server.orderbook.transactions.OrderSide;
import cross.server.orderbook.transactions.OrderType;

public abstract class OrderRequest extends Request {
    OrderParams values;

    public OrderRequest(OrderSide side, int size) {
        this.values = new OrderParams(side, size);
    }

    public OrderSide getSide() {
        return values.side;
    }

    public int getSize() {
        return values.size;
    }

    public abstract OrderType getType();
    public abstract int getPrice();
}
