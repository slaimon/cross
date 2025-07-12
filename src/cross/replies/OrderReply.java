package cross.replies;

import cross.exceptions.OrderException;

public class OrderReply implements Reply {
    protected int orderId = -1;

    public int getId()
        throws OrderException
    {
        if(this.isError())
            throw new OrderException();
        return orderId;
    }

    public boolean isError() {
        return orderId < 0;
    }
}
