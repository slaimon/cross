package cross.server.orderbook;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.TreeMap;

import cross.exceptions.CannotCancelOrderException;
import cross.server.orderbook.transactions.*;

public class StopOrderBook {
    TreeMap<Integer,PriceLevel> ask = new TreeMap<>();
    TreeMap<Integer,PriceLevel> bid = new TreeMap<>();

    public synchronized void placeOrder(Order order) {
        TreeMap<Integer, PriceLevel> stopMap =
            order.isAsk() ? ask : bid;
        
        synchronized (stopMap) {
            PriceLevel level = stopMap.get(order.getPrice());
            if (level == null) {
                level = new PriceLevel(order);
                stopMap.put(order.getPrice(), level);
            } else {
                level.placeOrder(order);
            }
        }
    }

    public synchronized void cancelOrder(Order order)
        throws CannotCancelOrderException
    {
        TreeMap<Integer, PriceLevel> stopMap =
            order.isAsk() ? ask : bid;
        PriceLevel level = stopMap.get(order.getPrice());
        if (level == null)
            throw new CannotCancelOrderException("Order not found");
        
        synchronized (level) {
            level.cancelOrder(order);
            if (level.isEmpty())
                stopMap.remove(order.getPrice());
        }
    }

    /**
     * Aggiunge alla coda orders tutti gli ordini di tutti i livelli elencati in prices.
     * @param orders coda di ordini da evadere, contiene il risultato a fine chiamata.
     * @param map lato dello Stop Order Book su cui agire.
     * @param prices livelli di prezzo su cui agire.
     */
    private void triggerMap(Queue<Order> orders, TreeMap<Integer,PriceLevel> map, List<Integer> prices) {
        for (Integer stopPrice : prices) {
            PriceLevel level = map.get(stopPrice);
            while (level != null && !level.isEmpty()) {
                Order stopOrder = level.poll();
                orders.add(stopOrder);
            }
            map.remove(stopPrice);
        }
    }

    private List<Integer> getTriggeredBidPrices(LimitOrderBook limit) {
        int bestAsk = limit.getBestAskPrice();
        return new ArrayList<>(
            bid.headMap(bestAsk, true)
            .keySet()
        );
    }

    private List<Integer> getTriggeredAskPrices(LimitOrderBook limit) {
        int bestBid = limit.getBestBidPrice();
        return new ArrayList<>(
            ask.tailMap(bestBid, true)
            .keySet()
        );
    }

    public boolean isEmpty() {
        return ask.isEmpty() && bid.isEmpty();
    }

    /**
     * Restituisce una coda di priorità che contiene tutti gli stop order
     * che necessitano di essere eseguiti.
     * @param limit Limit Order Book
     */
    public Queue<Order> getTriggeredOrders(LimitOrderBook limit) {
        Queue<Order> orders = new LinkedList<>();

        synchronized (limit) {
            synchronized (bid) {
                triggerMap(orders, bid, getTriggeredBidPrices(limit));
            }
            synchronized (ask) {
                triggerMap(orders, ask, getTriggeredAskPrices(limit));
            }
        }
        return orders;
    }
}
