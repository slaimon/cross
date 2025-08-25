package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class StopOrderRequest extends OrderRequest {
    private LimitOrderParams values;
    
    public StopOrderRequest(OrderSide side, int size, int price) {
        super(side, price);
        this.values = new LimitOrderParams(side, size, price);
        this.operation = RequestType.insertStopOrder;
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
        return OrderType.stop;
    }
}
