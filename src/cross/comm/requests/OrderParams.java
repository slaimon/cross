package cross.comm.requests;

import cross.transactions.OrderSide;

public class OrderParams extends RequestParams {
    public OrderSide side;
    public int size;
    public int price;

    public OrderParams(OrderSide side, int size) {
        this.side = side;
        this.size = size;
    }
}
