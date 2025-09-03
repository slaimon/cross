package cross.transactions;

public abstract class Transaction {
   protected int id;
   protected OrderType orderType;
   protected OrderSide side;
   protected int size;
   protected int price;

    public int getId() {
        return id;
    }
    
    public boolean isAsk() {
        return side == OrderSide.ask;
    }

    public boolean isBid() {
        return side == OrderSide.bid;
    }

    public boolean isLimit() {
        return orderType == OrderType.limit;
    }

    public boolean isMarket() {
        return orderType == OrderType.market;
    }

    public boolean isStop() {
        return orderType == OrderType.stop;
    }

    public OrderSide getSide() {
        return side;
    }

    public OrderType getType() {
        return orderType;
    }

    public int getSize() {
        return size;
    }

    public int getPrice() {
        return price;
    }
    
    public double getPriceDollars() {
        return price/1000.0;
    }

    public double getVolumeDollars() {
        return size*price/1000.0;
    }
}
