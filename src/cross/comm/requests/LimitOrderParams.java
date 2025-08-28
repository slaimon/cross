package cross.comm.requests;

import cross.transactions.OrderSide;

public class LimitOrderParams extends OrderParams {
    public LimitOrderParams(OrderSide side, int size, int price) {
        super(side, size);
        this.price = price;
    }
}
