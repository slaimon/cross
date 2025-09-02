package cross.comm.notifications;

import cross.transactions.OrderSide;

public class PriceNotification extends Notification {
    private int price;
    private OrderSide side;
    private boolean over;

    public PriceNotification(OrderSide side, boolean over, int price) {
        this.notification = NotificationType.priceLevel;
        this.side = side;
        this.over = over;
        this.price = price;
    }

    public boolean isAsk() {
        return OrderSide.ask.equals(side);
    }
    public boolean isBid() {
        return !isAsk();
    }

    public boolean isOver() {
        return over;
    }
    public boolean isUnder() {
        return !isOver();
    }

    public int getPrice() {
        return price;
    }

    public String getMessage() {
        return "Price Alert: " + (isAsk() ? "ask" : "bid") + " price is now "
            + (isOver() ? "over" : "under") + " " + price/1000.0 + " USD/BTC";
    }
}
