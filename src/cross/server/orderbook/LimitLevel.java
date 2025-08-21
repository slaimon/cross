package cross.server.orderbook;

import cross.server.orderbook.transactions.Order;

public class LimitLevel extends PriceLevel {
    public LimitLevel(Order order) {
        super(order);
    }

    public synchronized void setTopOrderSize(int newSize) {
        Order topOrder = orders.peek();
        this.size -= topOrder.getSize();
        topOrder.setSize(newSize);
        this.size += newSize;
    }
}
