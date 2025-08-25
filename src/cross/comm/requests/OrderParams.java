package cross.comm.requests;

import cross.server.orderbook.transactions.OrderSide;

public class OrderParams {
    public OrderSide side;
    public int size;
    public int price;

    public OrderParams(OrderSide side, int size) {
        this.side = side;
        this.size = size;
    }
}
