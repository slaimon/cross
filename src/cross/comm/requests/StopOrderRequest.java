package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class StopOrderRequest extends Request {
    private OrderParams values;
    
    public StopOrderRequest(OrderSide side, int size, int price) {
        this.operation = RequestType.insertStopOrder;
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
        return OrderType.stop;
    }
}
