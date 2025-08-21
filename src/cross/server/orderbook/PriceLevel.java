package cross.server.orderbook;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cross.exceptions.CannotCancelOrderException;
import cross.server.orderbook.transactions.*;

public class PriceLevel {
    protected Queue<Order> orders = new ConcurrentLinkedQueue<>();
    protected int price;
    protected int size;

    public PriceLevel(Order order) {
        this.price = order.getPrice();
        this.size = order.getSize();
        orders.add(order);
    }

    public synchronized void placeOrder(Order order) {
        orders.add(order);
        size += order.getSize();
    }

    public void cancelOrder(Order order)
        throws CannotCancelOrderException
    {
        if (!orders.remove(order))
            throw new CannotCancelOrderException("Cannot find order");
        else {
            size -= order.getSize();
        }
    }

    public synchronized Order poll() {
        Order order = orders.poll();
        this.size -= order.getSize();
        return order;
    }

    public boolean isEmpty() {
        return orders.isEmpty();
    }

    public int getPrice() {
        return price;
    }

    public int getSize() {
        return size;
    }

    public Iterator<Order> getOrders() {
        return orders.iterator();
    }

    public synchronized long getVolume() {
        return (long) size * price;
    }

    @Override
    public String toString() {
        return this.price/1000.0 + "\t" + this.size/1000.0 + "\t" + this.getVolume()/1000.0;
    }
}
