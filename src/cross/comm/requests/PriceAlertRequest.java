package cross.comm.requests;

import cross.comm.notifications.PriceNotification;
import cross.transactions.OrderSide;

public class PriceAlertRequest extends Request {
    private PriceNotification values;

    public PriceAlertRequest(OrderSide side, boolean over, int price) {
        this.operation = RequestType.priceAlert;
        this.values = new PriceNotification(side, over, price);
    }

    public PriceNotification getNotification() {
        return values;
    }
}
