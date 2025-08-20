package cross.server.orderbook;

import java.util.TreeMap;

public class OrderBookSide {
    private TreeMap<Integer,LimitLevel> levels;
    private long totalSize;
    private OrderSide side;

    public OrderBookSide(OrderSide side) {
        this.side = side;
        this.totalSize = 0;
        this.levels = new TreeMap<>();
    }

    public synchronized void place(Order order) {
        LimitLevel level = levels.get(order.getPrice());
        totalSize -= level.getSize();
        level.place(order);
        totalSize += level.getSize();
    }

    public long getTotalSize() {
        return totalSize;
    }

    public LimitLevel getLevel(int price) {
        return levels.get(price);
    }

    public OrderSide getSide() {
        return side;
    }
}
