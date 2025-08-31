package cross.comm;

import java.util.List;
import cross.transactions.Order;

public class FailedOrdersNotification extends Notification {
    List<Order> orders;

    public FailedOrdersNotification(List<Order> orders) {
        this.notification = "failedOrders";
        this.orders = orders;
    }

    public List<Order> getFailedOrders() {
        return orders;
    }
}
