import java.util.List;
import cross.exceptions.*;
import cross.server.orderbook.*;
import cross.server.orderbook.transactions.*;

public class OBTestMain {
    // Imposta la condizione iniziale che si trova nella Fig.2 della consegna
    public static OrderBook init_ob() {
        OrderBook ob = new OrderBook();
        try {
            // ask
            ob.placeOrder(
                "a11",
                OrderSide.ask,
                OrderType.limit,
                15,
                1111000);
            ob.placeOrder(
                "a12",
                OrderSide.ask,
                OrderType.limit,
                20,
                1111000);
            ob.placeOrder(
                "a21",
                OrderSide.ask,
                OrderType.limit,
                20,
                1110000);
            ob.placeOrder(
                "a22",
                OrderSide.ask,
                OrderType.limit,
                10,
                1110000);
            ob.placeOrder(
                "a23",
                OrderSide.ask,
                OrderType.limit,
                25,
                1110000);
            // bid
            ob.placeOrder(
                "b11",
                OrderSide.bid,
                OrderType.limit,
                30,
                1109000);
            ob.placeOrder(
                "b12",
                OrderSide.bid,
                OrderType.limit,
                10,
                1109000);
            ob.placeOrder(
                "b13",
                OrderSide.bid,
                OrderType.limit,
                20,
                1109000);
            ob.placeOrder(
                "b21",
                OrderSide.bid,
                OrderType.limit,
                10,
                1108000);
            ob.placeOrder(
                "b22",
                OrderSide.bid,
                OrderType.limit,
                20,
                1108000);
            ob.placeOrder(
                "b23",
                OrderSide.bid,
                OrderType.limit,
                20,
                1108000);
        } catch (EmptyOrderBookException e) {}
        return ob;
    }

    public static int putOrder(OrderBook ob, Order order) {
        int id = -1;
        try {
            id = ob.placeOrder(
                    order.getUsername(),
                    order.getSide(),
                    order.getType(),
                    order.getSize(),
                    order.getPrice());
        } catch (EmptyOrderBookException e) {
            System.out.println("FAILED: " + order.toString());
        }
        return id;
    }

    // Fig.2, es.1 (Buy60@Market)
    public static void test_1(OrderBook ob) {
        putOrder(ob,
            new Order(
                0,
                "buy60_market",
                OrderSide.bid,
                OrderType.market,
                60,
                -1
            )
        );
    }

    // Fig.2, es.2 (Buy25@1108)
    public static void test_2(OrderBook ob) {
        putOrder(ob,
                new Order(
                0,
                "buy25_1108",
                OrderSide.bid,
                OrderType.limit,
                25,
                1108000
            )
        );
    }

    // Fig.2, es.3 (Sell25@Market)
    public static void test_3(OrderBook ob) {
        putOrder(ob,
            new Order(
                0,
                "sell25_market",
                OrderSide.ask,
                OrderType.market,
                25,
                -1
            )
        );
    }

    // Fig.2, es.4 (Buy100@1110)
    public static void test_4(OrderBook ob) {
        putOrder(ob,
            new Order(
                0,
                "buy100_1110",
                OrderSide.bid,
                OrderType.limit,
                100,
                1110000
            )
        );
    }

    // Stop order (ask)
    public static void test_5(OrderBook ob) {
        int price1 = 1108;
        int price2 = 1109;
        putOrder(ob,
            new Order(
                0,
                "stop-sell10_"+price1,
                OrderSide.ask,
                OrderType.stop,
                10,
                price1*1000)
        );
        putOrder(ob,
            new Order(
                0,
                "sell60_"+price2,
                OrderSide.ask,
                OrderType.limit,
                60,
                price2*1000)
        );
    }

    // Stop order (bid)
    public static void test_6(OrderBook ob) {
        int price1 = 1111;
        int price2 = 1110;
        putOrder(ob,
            new Order(
                0,
                "stop-buy10_"+price1,
                OrderSide.bid,
                OrderType.stop,
                10,
                price1*1000)
        );
        putOrder(ob,
            new Order(
                0,
                "buy60_"+price2,
                OrderSide.bid,
                OrderType.limit,
                60,
                price2*1000)
        );
    }

    // Failing market order (bid)
    public static void test_7(OrderBook ob) {
        putOrder(ob,
            new Order(
                0,
                "buyTooMuch",
                OrderSide.bid,
                OrderType.market,
                100,
                -1)    
        );
    }

    // Failing market order (ask)
    public static void test_8(OrderBook ob) {
        putOrder(ob,
            new Order(
                0,
                "sellTooMuch",
                OrderSide.ask,
                OrderType.market,
                120,
                -1)    
        );
    }

    // Failing stop order (bid)
    public static void test_9(OrderBook ob) {
        int price1 = 1111;
        int price2 = 1110;
        putOrder(ob,
            new Order(
                0,
                "stop-buyTooMuch_"+price1,
                OrderSide.bid,
                OrderType.stop,
                50,
                price1*1000)
        );
        putOrder(ob,
            new Order(
                0,
                "buy60_"+price2,
                OrderSide.bid,
                OrderType.limit,
                60,
                price2*1000)
        );
    }

    // Failing stop order (ask)
    public static void test_10(OrderBook ob) {
        int price1 = 1108;
        int price2 = 1109;
        putOrder(ob,
            new Order(
                0,
                "stop-sellTooMuch_"+price1,
                OrderSide.ask,
                OrderType.stop,
                60,
                price1*1000)
        );
        putOrder(ob,
            new Order(
                0,
                "sell60_"+price2,
                OrderSide.ask,
                OrderType.limit,
                60,
                price2*1000)
        );
    }

    // Cancel limit order
    public static void test_11(OrderBook ob) {
        int id = putOrder(ob,
                    new Order(
                        0,
                        "cancel-limit",
                        OrderSide.bid,
                        OrderType.limit,
                        100,
                        1107000
                    )
        );
        try {
            ob.cancelOrder("cancel-limit", id);
        } catch (CannotCancelOrderException e) {
            System.out.println("Cannot cancel order: " + e.getMessage());
        }
    }

    // Cancel stop order
    public static void test_12(OrderBook ob) {
        int id = putOrder(ob,
                    new Order(
                        0,
                        "cancel-stop",
                        OrderSide.bid,
                        OrderType.stop,
                        100,
                        1112000
                    )
        );
        try {
            ob.cancelOrder("cancel-stop", id);
        } catch (CannotCancelOrderException e) {
            System.out.println("Cannot cancel order: " + e.getMessage());
        }
    }

    // Cancel order after processing
    public static void test_13(OrderBook ob) {
        int id = putOrder(ob,
                    new Order(
                        0,
                        "cancel-denied",
                        OrderSide.bid,
                        OrderType.limit,
                        50,
                        1110000
                    )
        );
        try {
            ob.cancelOrder("cancel-denied", id);
        } catch (CannotCancelOrderException e) {
            System.out.println("Cannot cancel order: " + e.getMessage());
        }
    }

    public static void main(String[] argv) {
        OrderBook ob = init_ob();
        System.out.print("Before:\n" + ob.toString() + "\n");

        test_13(ob);

        System.out.println("Transactions:");
        List<FulfilledOrder> fos = ob.pollRecentTrades();
        for (FulfilledOrder fo : fos) {
            System.out.println(fo.toString());
        }

        System.out.println("-------------");

        System.out.println("Failed stop orders:");
        List<Order> fails = ob.pollFailedStopOrders();
        for (Order fo : fails) {
            System.out.println(fo.toString());
        }

        System.out.print("\nAfter:\n"+ob.toString());
    }
}
