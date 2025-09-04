package cross.history;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

import cross.transactions.Trade;

public class TradeHistory {
    private static ZoneId GMT = ZoneId.of("Etc/GMT");

    private static Trade dummyStart(LocalDate date) {
        return new Trade(Integer.MIN_VALUE,
            date.atStartOfDay(GMT).toEpochSecond());
    }

    private static Trade dummyEnd(LocalDate date) {
        return new Trade(Integer.MAX_VALUE,
            date.plusDays(1).atStartOfDay(GMT).toEpochSecond()-1);
    }

    private static Comparator<Trade> priceComparator =
        new Comparator<Trade>() {
            public int compare(Trade a, Trade b) {
                return Integer.compare(
                    a.getPrice(),
                    b.getPrice());
            }
        };
    

    /*
     * Per memorizzare le transazioni uso un ConcurrentSkipListSet
     * ordinato secondo il timestamp delle transazioni.
     * Se due operazioni sono state eseguite nello stesso secondo,
     * ha precedenza quella con ID minore (ordine piazzato prima).
     */
    private static Comparator<Trade> timeComparator =
        new Comparator<Trade>() {
            public int compare(Trade a, Trade b) {
                long ta = a.getTimestamp();
                long tb = b.getTimestamp();

                if (ta == tb) {
                    return Integer.compare(
                        a.getId(),
                        b.getId());
                }
                return Long.compare(ta,tb);
            }
        };

    private ConcurrentSkipListSet<Trade> history =
        new ConcurrentSkipListSet<>(timeComparator);

    /**
     * Crea un nuovo storico vuoto.
     */
    public TradeHistory() {}

    /**
     * Crea un nuovo storico a partire dai dati forniti.
     * @param history lista di transazioni.
     */
    public TradeHistory(List<Trade> history) {
        this.history.addAll(history);
    }

    /**
     * Aggiungi una nuova transazione.
     * @param trade transazione da aggiungere.
     */
    public void add(Trade trade) {
        history.add(trade);
    }

    /**
     * Aggiungi una collezione di nuove transazioni.
     * @param trades transazioni da aggiungere.
     */
    public void addAll(Collection<Trade> trades) {
        history.addAll(trades);
    }

    /**
     * @return la transazione più recente.
     */
    public Trade getLast() {
        return history.last();
    }

    /**
     * @return true sse lo storico è vuoto.
     */
    public boolean isEmpty() {
        return history.isEmpty();
    }

    public NavigableSet<Trade> getAllTradesFromDay(LocalDate date) {
        return history.subSet(dummyStart(date), dummyEnd(date));
    }

    /**
     * Calcola i dati giornalieri del mercato per la data fornita.
     * @param history storico ordini.
     * @param date data di interesse.
     * @return un TradeDay oppure `null` se la data non contiene transazioni.
     */
    public TradeDay getTradeDay(LocalDate date) {
        NavigableSet<Trade> trades = getAllTradesFromDay(date);
        if (trades.isEmpty())
            return null;
        return new TradeDay(
            date, 
            trades.first().getPrice(),
            trades.last().getPrice(),
            Collections.max(trades, priceComparator).getPrice(),
            Collections.min(trades, priceComparator).getPrice()
        );
    }

    /**
     * Restituisce una lista dei dati giornalieri per il mese fornito. 
     * @param month mese di riferimento.
     * @return lista dei dati giornalieri.
     */
    public List<TradeDay> getTradeMonth(YearMonth month) {
        List<TradeDay> days = new LinkedList<>();

        for(LocalDate date = month.atDay(1);
            !date.isAfter(month.atEndOfMonth());
            date = date.plusDays(1))
        {
            TradeDay day = getTradeDay(date);
            if (day != null)
                days.add(day);
        }

        return days;
    }

    public List<Trade> getAllTrades() {
        return new LinkedList<>(history);
    }
}
