package cross.server.orderbook;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class LimitLevel {
    private Queue<Order> orders;
    private int price;
    private int size;

    public LimitLevel(Order order) {
        this.price = order.getPrice();
        this.size = order.getSize();
        this.orders = new ConcurrentLinkedQueue<>();
        orders.add(order);
    }

    public void place(Order order) {
        synchronized (this) {
            orders.add(order);
            price += order.getPrice();
            size += order.getSize();
        }
    }

    public int getPrice() {
        return price;
    }

    public int getSize() {
        return size;
    }

    public synchronized int getVolume() {
        return size * price;
    }
}
