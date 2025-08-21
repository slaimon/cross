package cross.server.orderbook;

import java.util.LinkedList;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeMap;

import cross.exceptions.CannotCancelOrderException;
import cross.exceptions.EmptyOrderBookException;
import cross.server.orderbook.transactions.*;

public class LimitOrderBook {
    TreeMap<Integer,LimitLevel> ask = new TreeMap<>();
    TreeMap<Integer,LimitLevel> bid = new TreeMap<>();

    /**
     * Esegue il matching tra due ordini, restituendo la dimensione massima di match e
     * aggiungendo i trades alla lista. Infine aggiorna le dimensioni degli ordini.
     * 
     * Dopo la chiamata è necessario controllare se l'ordine resting ha dimensione zero
     * e se sì, rimuoverlo dall'order book.
     * 
     * @param level livello di prezzo del resting order.
     * @param incoming ordine in arrivo.
     * @param resting ordine già presente sull'order book.
     * @param trades lista di ordini evasi in questa sessione di matching.
     * @return match size tra i due ordini.
     */
    private int pairwiseMatch(
        LimitLevel level,
        Order incoming,
        Order resting,
        List<FulfilledOrder> trades
    ) {
        int matchSize;

        synchronized (level) {
            matchSize = Math.min(incoming.getSize(), resting.getSize());
    
            // Crea un trade per la porzione match
            trades.add(new FulfilledOrder(incoming, matchSize, level.getPrice()));
            trades.add(new FulfilledOrder(resting, matchSize, level.getPrice()));
    
            // aggiorna le dimensioni degli ordini
            incoming.setSize(incoming.getSize() - matchSize);
            level.setTopOrderSize(resting.getSize() - matchSize);
        }

        return matchSize;
    }

    /**
     * Restituisce true sse un ordine può essere soddisfatto.
     * Gli ordini di tipo Limit possono sempre essere soddisfatti.
     * Un ordine di tipo Market o Stop è soddisfacibile sse il lato opposto del limit order book
     * ha dimensione pari o superiore alla dimensione dell'ordine fornito.
     * @param order ordine da controllare.
     * @return true sse l'ordine può essere soddisfatto.
     */
    private synchronized boolean isSatisfiable(Order order) {
        if (order.isLimit())
            return true;
        
        TreeMap<Integer,LimitLevel> opposite = order.isAsk() ? bid : ask;
        NavigableSet<Integer> set = order.isAsk() ?
            bid.descendingKeySet() : ask.navigableKeySet();

        int size = order.getSize();
        for (int price : set) {
            LimitLevel level = opposite.get(price);
            size -= level.getSize();
            if (size <= 0)
                return true;
        }

        return false;
    }

    /**
     * Effettua il matching di un ordine in arrivo con gli ordini presenti nel Limit Order Book.
     * Le transazioni finalizzate vengono restituite in una lista, e se un ordine è evaso completamente
     * il suo ID viene aggiunto alla lista deleteIDs.
     * @param incoming ordine in arrivo.
     * @param deleteIDs il metodo aggiunge a questa lista gli ID di ordini che sono stati evasi
     * completamente in questa sessione di matching. 
     * @return lista di transazioni finalizzate in questa sessione di matching.
     * @throws EmptyOrderBookException se un ordine di tipo Market o Stop non può essere evaso.
     */
    public synchronized List<FulfilledOrder> matchOrder(Order incoming, List<Integer> deleteIDs)
        throws EmptyOrderBookException
    {
        if (!isSatisfiable(incoming)) {
            throw new EmptyOrderBookException();
        }
        List<FulfilledOrder> trades = new LinkedList<>();
        TreeMap<Integer, LimitLevel> opposite = incoming.isAsk() ? bid : ask;
        
        // Se l'ordine è bid, effettua il matching con gli ask (ordine crescente)
        // Se l'ordine è ask, effettua il matching con i bid (ordine decrescente)
        Iterator<Integer> priceIter = incoming.isAsk() ?
            bid.descendingKeySet().iterator() :
            ask.navigableKeySet().iterator();

        // loop sui livelli di prezzo
        while (priceIter.hasNext() && incoming.getSize() > 0) {
            int price = priceIter.next();

            // se ho raggiunto un livello di prezzo incompatibile, esci
            if (!incoming.isCompatibleWith(price))
                break;

            LimitLevel level = opposite.get(price);
            if (level == null) continue;

            // loop sulla coda degli ordini
            Iterator<Order> orderIter = level.getOrders();
            while (orderIter.hasNext() && incoming.getSize() > 0) {
                Order resting = orderIter.next();
                pairwiseMatch(level, incoming, resting, trades);

                // Resting order evaso completamente: rimuovi
                if (resting.getSize() == 0) {
                    orderIter.remove();
                    deleteIDs.add(resting.getId());
                    if (level.isEmpty()) {
                        priceIter.remove();
                        opposite.remove(price);
                    }
                }
            }
        }

        // Se l'ordine non è stato evaso completamente ed è di tipo limit,
        // aggiungi il quantitativo rimanente all'order book.
        if (incoming.getSize() > 0 && incoming.isLimit()) {
            placeOrder(incoming);
        } else if (incoming.getSize() == 0) {
            deleteIDs.add(incoming.getId());
        }

        return trades;
    }

    /**
     * Piazza un nuovo ordine su questo limit order book, senza effettuare il matching.
     * @param incoming ordine da piazzare.
     */
    private void placeOrder(Order incoming) {
        TreeMap<Integer, LimitLevel> sideMap =
            (incoming.isAsk()) ? ask : bid;
        LimitLevel level = sideMap.get(incoming.getPrice());
        if (level == null) {
            level = new LimitLevel(incoming);
            sideMap.put(incoming.getPrice(), level);
        } else {
            level.placeOrder(incoming);
        }
    }

    public void cancelOrder(Order order)
        throws CannotCancelOrderException
    {
        TreeMap<Integer, LimitLevel> sideMap =
            (order.isAsk()) ? ask : bid;
        
        LimitLevel level = sideMap.get(order.getPrice());
        if (level == null)
            throw new CannotCancelOrderException("Order not found");
        
        synchronized (level) {
            level.cancelOrder(order);
            if (level.isEmpty())
                sideMap.remove(order.getPrice());
        }
    }

    /**
     * Restituisce il miglior prezzo di acquisto (prezzo più basso nel lato ask).
     * Se il lato ask è vuoto, restituisce +inf.
     */
    public int getBestAskPrice() {
        return (ask.isEmpty()) ? Integer.MAX_VALUE : ask.firstKey();
    }

    /**
     * Restituisce il miglior prezzo di vendita (prezzo più alto nel lato bid).
     * Se il lato bid è vuoto, restituisce zero.
     */
    public int getBestBidPrice() {
        return (bid.isEmpty()) ? 0 : bid.lastKey();
    }

    /**
     * Restituisce una stringa che rappresenta gli ordini aggregati di
     * un singolo lato del limit order book.
     * @param side quale lato rappresentare.
     */
    public String sideToString(OrderSide side) {
        TreeMap<Integer, LimitLevel> sideMap =
            side.equals(OrderSide.ask) ? ask : bid;
        String out = "";
            
        synchronized (sideMap) {
            Iterator<Integer> levels = sideMap.descendingKeySet().iterator();
            while (levels.hasNext()) {
                Integer priceLevel = levels.next();
                LimitLevel limitLevel = sideMap.get(priceLevel);
                out += limitLevel.toString() + '\n';
            }
        }
        
        return out;
    }

    @Override
    public String toString() {
        String out = "";
        out += "Price\tSize\tTotal\n";

        out += sideToString(OrderSide.ask);

        out += "------------------------------\n";
        // last fulfilled trade?
        // out += "------------------------------\n";

        out += sideToString(OrderSide.bid);

        return out;
    }
}
