package cross.comm.requests;

import cross.server.orderbook.transactions.*;

public class MarketOrderRequest extends Request {
    private MarketOrderParams values;
    
    public MarketOrderRequest(OrderSide side, int size) {
        this.operation = RequestType.insertMarketOrder;
        this.values = new MarketOrderParams(side, size);
    }

    public OrderSide getSide() {
        return this.values.side;
    }

    public int getSize() {
        return this.values.size;
    }

    public static OrderType getType() {
        return OrderType.market;
    }
}
