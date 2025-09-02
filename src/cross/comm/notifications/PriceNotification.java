package cross.comm.notifications;

public class PriceNotification extends Notification {
    private int price;

    public PriceNotification(int price) {
        this.notification = NotificationType.priceLevel;
        this.price = price;
    }

    public int getPrice() {
        return price;
    }

    public String getMessage() {
        return "Price Alert: 1 BTC = " + price/1000.0 + " USD";
    }
}
