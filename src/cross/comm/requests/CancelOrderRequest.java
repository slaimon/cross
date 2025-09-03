package cross.comm.requests;

public class CancelOrderRequest extends Request {
    class CancelOrderParams extends RequestParams {
        private int orderId;
        public CancelOrderParams(int orderID) {
            this.orderId = orderID;
        }
        public int getID() {
            return orderId;
        }
    }
    private CancelOrderParams values;
    
    public CancelOrderRequest(int orderID) {
        this.operation = RequestType.cancelOrder;
        this.values = new CancelOrderParams(orderID);
    }

    public int getID() {
        return values.getID();
    }
}
