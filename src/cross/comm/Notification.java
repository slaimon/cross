package cross.comm;

import java.util.List;
import cross.transactions.Transaction;

public class Notification implements Message {
    protected String notification;
    protected List<Transaction> transactions;

    public Notification(String type, List<Transaction> transactions) {
        this.transactions = transactions;
        this.notification = type;
    }
}
