package cross.comm.requests;

import cross.transactions.OrderSide;
import cross.transactions.OrderType;

public abstract class OrderRequest extends Request {
    protected OrderParams values;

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
