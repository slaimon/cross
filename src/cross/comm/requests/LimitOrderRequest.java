package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class LimitOrderRequest extends Request {
    private OrderParams values;
    
    public LimitOrderRequest(OrderSide side, int size, int price) {
        this.operation = RequestType.insertLimitOrder;
        this.values = new OrderParams(side, size, price);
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

    public static OrderType getType() {
        return OrderType.limit;
    }
}
