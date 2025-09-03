package cross.comm.notifications;

import cross.transactions.OrderSide;

public class PriceAlert extends Notification {
    private int price;
    private OrderSide side;
    private boolean over;

    public PriceAlert(OrderSide side, boolean over, int price) {
        this.notification = NotificationType.priceLevel;
        this.side = side;
        this.over = over;
        this.price = price;
    }

    public OrderSide getSide() {
        return side;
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

    /**
     * Restituisce true sse questo priceAlert "è implicato" da `alert`.
     * Più precisamente, vediamo gli alert come proposizioni logiche
     * del tipo "il prezzo corrente è maggiore/minore o uguale a this.price".
     * Se `this` rappresenta la proposizione P e `alert` rappresenta
     * la proposizione Q, allora isTriggered restituisce true sse Q implica P.
     * 
     * @param alert aggiornamento di prezzo.
     */
    public boolean isImplied(PriceAlert alert) {
        if (!alert.getSide().equals(side))
            return false;
        if (alert.isOver() != over)
            return false;
        
        if (over) {
            return alert.getPrice() >= price;
        }
        else {
            return alert.getPrice() <= price;
        }
    }

    public String getMessage() {
        return "Price Alert: " + (isAsk() ? "ask" : "bid") + " price is now "
            + (isOver() ? "over" : "under") + " " + price/1000.0 + " USD/BTC";
    }
}
