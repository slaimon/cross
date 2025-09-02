package cross.comm.requests;

import cross.comm.notifications.PriceAlert;
import cross.transactions.OrderSide;

public class PriceAlertRequest extends Request {
    private PriceAlert values;

    public PriceAlertRequest(OrderSide side, boolean over, int price) {
        this.operation = RequestType.priceAlert;
        this.values = new PriceAlert(side, over, price);
    }

    public PriceAlert getAlert() {
        return values;
    }
}
