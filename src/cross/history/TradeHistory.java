package cross.history;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

import cross.transactions.Trade;

public class TradeHistory {
    /*
     * Per memorizzare le transazioni uso un ConcurrentSkipListSet
     * ordinato secondo il timestamp delle transazioni.
     * Se due operazioni sono state eseguite nello stesso secondo,
     * ha precedenza quella con ID minore (ordine piazzato prima).
     */
    Comparator<Trade> comparator =
        new Comparator<Trade>() {
            public int compare(Trade a, Trade b) {
                long ta = a.getTimestamp();
                long tb = b.getTimestamp();

                if (ta == tb) {
                    return Integer.compare(
                        a.getId(),
                        b.getId());
                }
                return Long.compare(
                    a.getTimestamp(), 
                    b.getTimestamp());
            }
        };
    ConcurrentSkipListSet<Trade> history =
        new ConcurrentSkipListSet<>(comparator);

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
}
