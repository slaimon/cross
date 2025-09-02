package cross.server.orderbook;

import java.util.HashSet;
import cross.comm.notifications.PriceAlert;

/**
 * Un insieme di PriceAlert che supporta operazioni di rimozione e lookup
 * basate sull'implicazione logica.
 * 
 * Vedi la descrizione di PriceAlert.isImplied()
 */
public class PriceAlertSet extends HashSet<PriceAlert> {
    @Override
    public synchronized boolean add(PriceAlert alert) {
        return add(alert);
    }

    /**
     * Rimuove tutti gli alert X tali che `alert` implica X.
     * @param alert aggiornamento di prezzo.
     * @return true sse la collezione è stata modificata.
     */
    public synchronized boolean removeAllImplied(PriceAlert alert) {
        return removeIf(x -> x.isImplied(alert));
    }

    /**
     * Restituisce true sse l'insieme contiene almeno un alert X tale che
     * `alert` implica X.
     * @param alert aggiornamento di prezzo.
     */
    public synchronized boolean containsImplied(PriceAlert alert) {
        for (PriceAlert x : this) {
            if (x.isImplied(alert))
                return true;
        }
        return false;
    }
}
