package cross.comm.notifications;

import java.util.List;
import cross.transactions.Order;

public class FailedOrdersNotification extends Notification {
    List<Order> orders;

    public FailedOrdersNotification(List<Order> orders) {
        this.notification = NotificationType.failedOrders;
        this.orders = orders;
    }

    public List<Order> getFailedOrders() {
        return orders;
    }

    public String getMessage() {
        String msg = "Failed Stop Orders!\n";
        for (Order order : orders) {
            msg = msg + "Order ID " + order.getId() + " failed" + "\n";
        }
        return msg;
    }
}
