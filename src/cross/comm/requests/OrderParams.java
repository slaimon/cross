package cross.comm.requests;

import cross.server.orderbook.transactions.OrderSide;

public class OrderParams extends MarketOrderParams {
    public int price;

    public OrderParams(OrderSide side, int size, int price) {
        super(side, size);
        this.price = price;
    }
}
