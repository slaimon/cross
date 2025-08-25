package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class MarketOrderRequest extends OrderRequest {
    private OrderParams values;
    
    public MarketOrderRequest(OrderSide side, int size) {
        super(side, size);
        this.operation = RequestType.insertMarketOrder;
    }

    public OrderSide getSide() {
        return this.values.side;
    }

    public int getSize() {
        return this.values.size;
    }

    public int getPrice() {
        return -1;
    }

    public OrderType getType() {
        return OrderType.market;
    }
}
