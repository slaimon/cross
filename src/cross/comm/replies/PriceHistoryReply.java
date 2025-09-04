package cross.comm.replies;

import java.time.YearMonth;
import java.util.List;

import cross.history.TradeDay;

public class PriceHistoryReply extends DataReply {
    private List<TradeDay> days;
    private YearMonth month;

    /**
     * Crea una risposta di errore.
     */
    public PriceHistoryReply() {
        this.OK = false;
        this.days = null;
    }

    /**
     * Incapsula i dati forniti.
     * @param days dati di mercato.
     * @param month mese di riferimento.
     */
    public PriceHistoryReply(List<TradeDay> days, YearMonth month) {
        this.OK = true;
        this.days = days;
        this.month = month;
    }

    /**
     * @return il mese di riferimento.
     */
    public YearMonth getMonth() {
        return month;
    }

    /**
     * @return i dati di mercato.
     */
    public List<TradeDay> getDays() {
        return days;
    }
}
