package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class LimitOrderRequest extends OrderRequest {
    public LimitOrderRequest(OrderSide side, int size, int price) {
        super(side, size);
        this.values = new LimitOrderParams(side, size, price);
        this.operation = RequestType.insertLimitOrder;
    }

    public OrderSide getSide() {
        return this.values.side;
    }

    public int getSize() {
        return this.values.size;
    }

    public int getPrice() {
        return this.values.price;
    }

    public OrderType getType() {
        return OrderType.limit;
    }
}
