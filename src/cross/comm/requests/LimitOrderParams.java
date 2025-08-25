package cross.comm.requests;

import cross.server.orderbook.transactions.OrderSide;

public class LimitOrderParams extends OrderParams {
    public int price;

    public LimitOrderParams(OrderSide side, int size, int price) {
        super(side, size);
        this.price = price;
    }
}
