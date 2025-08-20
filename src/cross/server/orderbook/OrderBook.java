package cross.server.orderbook;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderBook {
    private List<Trade> history;
    private List<Order> stop; // chiaramente va organizzato per livelli di prezzo
    private LimitOrderBook limit;
    private AtomicInteger progressiveId;
    private int id() {
        return progressiveId.getAndIncrement();
    }

    /**
     * Crea un OrderBook vuoto.
     */
    public OrderBook() {
        this.progressiveId = new AtomicInteger(0);
        this.history = new LinkedList<>();
    }

    /**
     * Crea un OrderBook con uno storico di ordini evasi.
     */
    public OrderBook(List<Trade> history) {
        int lastId = history.getLast().getId();
        this.progressiveId = new AtomicInteger(lastId+1);
        this.history = history;
    }

    /**
     * Crea un nuovo ordine con i parametri forniti.
     */
    private Order createOrder(String username, OrderSide side, OrderType type, int size, int price) {
        int id = id();
        Order order = new Order(id, username, side, type, size, price);
        return order;
    }

    /**
     * Piazza un nuovo Market Order.
     * @param username nome dell'utente che ha piazzato l'ordine.
     * @param side lato dell'ordine.
     * @param size dimensione dell'ordine.
     * @return
     */
    public int placeMarketOrder(String username, OrderSide side, int size) {
        Order order = createOrder(username, side, OrderType.market, size, 0);
        // elabora l'ordine
            // passa a limit per l'elaborazione
        return order.getId();
    }

    /**
     * Piazza un nuovo Stop Order.
     * @param username nome dell'utente che ha piazzato l'ordine.
     * @param side lato dell'ordine.
     * @param size dimensione dell'ordine.
     * @param price prezzo di Stop.
     * @return
     */
    public int placeStopOrder(String username, OrderSide side, int size, int price) {
        Order order = createOrder(username, side, OrderType.stop, size, price);
        synchronized (limit) { 
            int marketPrice = limit.getMarketPrice(side);
            if (side.equals(OrderSide.bid) && marketPrice < price) {
                stop.add(order);
            }
            else if (side.equals(OrderSide.ask) && marketPrice > price) {
                stop.add(order);
            }
            else return placeMarketOrder(username, side, size);
            // se è bid e p < stop allora inserisci in stop
            // se è ask e p > stop allora inserisci in stop
            // altrimenti return placeMarketOrder(order)
        }
        return order.getId();
    }

    /**
     * Piazza un nuovo Limit Order.
     * @param username nome dell'utente che ha piazzato l'ordine.
     * @param side lato dell'ordine.
     * @param size dimensione dell'ordine.
     * @param price prezzo limite.
     * @return
     */
    public int placeLimitOrder(String username, OrderSide side, int size, int price) {
        Order order = createOrder(username, side, OrderType.limit, size, price);
        // elabora l'ordine
            // inserisci in limit
        return order.getId();
    }

    public void printHistory() {
        System.out.print(history);
    } 
}
