package cross.server.orderbook;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;

public class LimitOrderBook {
    // TODO: cambiare l'ordine di una delle due TreeMap
    // in modo che firstKey restituisca il prezzo di mercato
    // (valore minimo per ask, massimo per bid)
    TreeMap<Integer,LimitLevel> ask = new TreeMap<>();
    TreeMap<Integer,LimitLevel> bid = new TreeMap<>();

    Map<OrderSide,TreeMap<Integer,LimitLevel>> book =
        Map.of(
            OrderSide.ask, ask,
            OrderSide.bid, bid
        );

    // TODO: attenzione!
    // devo considerare anche i market order, che non hanno un prezzo fisso.
    // per farlo devo avere accesso rapido alla size complessiva di un side.
    // ---> finalmente classe wrap per TreeMap<Integer,LimitLevel> ?
    private boolean canBeFulfilled(Order order) {
        TreeMap<Integer,LimitLevel> side = book.get(order.getSide());
        int maxSize = side.get(order.getPrice()).getSize();

        if (order.getSize() > maxSize)
            return false;
        else return true;
    }

    public synchronized int getMarketPrice(OrderSide orderSide) {
        TreeMap<Integer,LimitLevel> side = book.get(orderSide);

        try {
            return side.firstKey();
        } catch (NoSuchElementException e) {
            throw new DryMarketException(); // ??? TODO
        }
    }
}
