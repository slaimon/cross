package cross.comm.requests;

import cross.server.orderbook.transactions.OrderSide;

public class MarketOrderParams {
    public OrderSide side;
    public int size;
    public int price;

    public MarketOrderParams(OrderSide side, int size) {
        this.side = side;
        this.size = size;
    }
}
