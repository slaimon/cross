package cross.server.orderbook;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import cross.exceptions.CannotCancelOrderException;
import cross.exceptions.EmptyOrderBookException;
import cross.history.TradeHistory;
import cross.transactions.*;

public class OrderBook {
    // Mantiene uno storico anonimo di ordini evasi da tempo.
    private TradeHistory history = new TradeHistory();

    // Lista di ordini evasi di recente, i cui utenti non sono ancora stati notificati.
    private List<FulfilledOrder> recent = new LinkedList<>();

    // Lista di ordini falliti di recente, i cui utenti non sono ancora stati notificati.
    private List<Order> failed = new LinkedList<>();

    // Mappa per ritrovare i resting orders in modo efficiente.
    private Map<Integer,Order> idOrders = new ConcurrentHashMap<>();

    // Order Books
    private StopOrderBook stop = new StopOrderBook();
    private LimitOrderBook limit = new LimitOrderBook();

    // ID progressivo univoco
    private AtomicInteger progressiveId = new AtomicInteger(0);
    private int id() {
        return progressiveId.getAndIncrement();
    }

    /**
     * Crea un Order Book vuoto.
     */
    public OrderBook() {}

    /**
     * Crea un Order Book con uno storico di ordini evasi.
     */
    public OrderBook(List<Trade> history) {
        TreeSet<Integer> usedIds = new TreeSet<>();
        for (Trade t : history) {
            usedIds.add(t.getId());
        }
        int lastId = usedIds.last();
        this.progressiveId = new AtomicInteger(lastId+1);
        this.history = new TradeHistory(history);
    }

    /**
     * Restituisce la lista degli ordini evasi di recente, i cui utenti
     * non sono ancora stati notificati. Quando viene chiamato, questo
     * metodo sposta tutti gli ordini recenti nello storico; è quindi
     * necessario che il chiamante si occupi di inviare le notifiche.
     */
    public List<FulfilledOrder> pollRecentTrades() {
        List<FulfilledOrder> copy;
        synchronized (recent) {
            copy = new LinkedList<>(recent);

            List<Trade> trades = new LinkedList<>();
            // anonimizza gli scambi avvenuti di recente
            for (FulfilledOrder fo : recent) {
                trades.add(new Trade(fo));
            }
            recent.clear();

            synchronized (history) {
                // trascrivili nello storico
                history.addAll(trades);
            }
        }
        return copy;
    }

    /**
     * Restituisce la lista degli ordini falliti, i cui utenti non sono
     * ancora stati notificati. Quando viene chiamato, questo metodo elimina
     * la lista degli ordini falliti; è quindi necessario che il chiamante
     * si occupi di inviare le notifiche.
     */
    public List<Order> pollFailedStopOrders() {
        List<Order> copy;
        synchronized (failed) {
            copy = new LinkedList<>(failed);
            failed.clear();
        }
        return copy;
    }

    /**
     * Crea un nuovo ordine con i parametri forniti.
     */
    private Order createOrder(String username, OrderSide side, OrderType type, int size, int price) {
        int id = id();
        Order order = new Order(id, username, side, type, size, price);
        idOrders.putIfAbsent(id, order);
        return order;
    }
    
    /**
     * Annulla l'ordine con l'ID specificato sse sono soddisfatte tutte le condizioni seguenti:
     * - l'ordine è stato piazzato in precedenza.
     * - l'ordine non è ancora stato evaso.
     * - lo username fornito coincide con l'autore dell'ordine.
     * Se una qualsiasi di queste condizioni non è verificata la chiamata fallisce: l'Order
     * Book NON viene modificato in alcun modo e viene lanciata un'eccezione.
     * 
     * @param username nome dell'utente che richiede la cancellazione dell'ordine.
     * @param orderId ID ordine.
     * @throws CannotCancelOrderException se l'ordine non può essere annullato.
     */
    public synchronized void cancelOrder(String username, int orderId)
        throws CannotCancelOrderException
    {
        Order order = idOrders.get(orderId);
        if (order == null)
            throw new CannotCancelOrderException("Order not found");
        if (!order.getUsername().equals(username))
            throw new CannotCancelOrderException("Order does not belong to user");
        
        if (order.isStop()) {
            stop.cancelOrder(order);
        } else if (order.isLimit()) {
            limit.cancelOrder(order);
        } else if (order.isMarket()) {
            throw new CannotCancelOrderException("Cannot cancel a market order");
        }
    }

    /**
     * Piazza un nuovo ordine con i parametri forniti. Restituisce l'ID ordine
     * che può essere usato per annullarlo.
     * @param username nome dell'utente che piazza l'ordine.
     * @param side lato dell'ordine (ask/bid).
     * @param type tipo di ordine (market/limit/stop).
     * @param size dimensione dell'ordine in mBTC.
     * @param price prezzo unitario in $/BTC.
     * @return codice identificativo dell'ordine.
     * @throws EmptyOrderBookException se un ordine market non può essere eseguito.
     */
    public int placeOrder(String username, OrderSide side, OrderType type, int size, int price)
        throws EmptyOrderBookException
    {
        Order order = createOrder(username, side, type, size, price);
        List<FulfilledOrder> trades = null;
        List<Integer> deleteIDs = new LinkedList<>();

        if (order.isStop()) {
            stop.placeOrder(order);
            trades = List.of();
        } else {
            trades = limit.matchOrder(order, deleteIDs);
        }

        // Aggiungi gli scambi effettuati alla lista delle transazioni recenti
        synchronized (recent) {
            recent.addAll(trades);
        }

        // Controlla gli stop order dopo ogni ordine effettuato con successo
        if (!stop.isEmpty()) {
            triggerStopOrders(deleteIDs);
        }

        // Infine rimuovi gli ordini esauriti dalla mappa degli ID
        synchronized (idOrders) {
            for (int id : deleteIDs) {
                idOrders.remove(id);
            }
        }

        return order.getId();
    }

    /**
     * Attiva gli stop order e li esegue, se necessario.
     * Gli stop order impossibili da eseguire vengono aggiunti alla lista failed.
     * Gli ordini esauriti vengono aggiunti alla lista deleteIDs.
     * @param deleteIDs il metodo aggiunge a questa lista gli ID degli ordini che
     * sono stati evasi completamente dalla chiamata.
     */
    private void triggerStopOrders(List<Integer> deleteIDs) {
        synchronized (limit) {
            for (Order order : stop.getTriggeredOrders(limit)) {
                List<FulfilledOrder> trades = List.of();
                try {
                    trades = limit.matchOrder(order, deleteIDs);
                } catch (EmptyOrderBookException e) {
                    failed.add(order);
                    idOrders.remove(order.getId());
                }
                synchronized (recent) {
                    recent.addAll(trades);
                }
            }
        }
    }

    /**
     * Restituisce l'ultima transazione effettuata.
     */
    public Trade getLastTrade() {
        if (!recent.isEmpty()) {
            return new Trade(recent.getLast());
        }
        if (!history.isEmpty()) {
            return history.getLast();
        }
        return null;
    }

    /**
     * Restituisce il miglior prezzo di vendita o di acquisto.
     * @param side lato a cui si è interessati.
     * @return prezzo di mercato.
     */
    public int getMarketPrice(OrderSide side) {
        if (side.equals(OrderSide.ask)) {
            return limit.getBestAskPrice();
        } else {
            return limit.getBestBidPrice();
        }
    }

    private String tradeStats(Trade trade) {
        return trade.getPriceDollars() + " "
                + (trade.isBid() ? "UP" : "DOWN");
    }

    public TradeHistory getHistory() {
        return history;
    } 

    @Override
    public String toString() {
        Trade lastTrade = getLastTrade();
        String separator = "------------------------------\n";
        return "Price\tSize\tTotal\n"
                + limit.sideToString(OrderSide.ask)
                + separator
                + ((lastTrade != null) ? tradeStats(lastTrade) + "\n" + separator : "")
                + limit.sideToString(OrderSide.bid);
    }
}
