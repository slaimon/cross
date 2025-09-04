package cross.history;

import java.time.LocalDate;

public class TradeDay {
    private LocalDate date;
    private int open;
    private int close;
    private int max;
    private int min;

    /**
     * Compila i dati giornalieri del mercato in una struttura.
     * @param date data di riferimento.
     * @param open prezzo di apertura.
     * @param close prezzo di chiusura.
     * @param max prezzo massimo raggiunto.
     * @param min prezzo minimo raggiunto.
     */
    public TradeDay(LocalDate date, int open, int close, int max, int min) {
        this.date = date;
        this.open = open;
        this.close = close;
        this.max = max;
        this.min = min;
    }

    /**
     * @return il prezzo di apertura.
     */
    public int getOpen() {
        return open;
    }

    /**
     * @return il prezzo di chiusura.
     */
    public int getClose() {
        return close;
    }

    /**
     * @return il prezzo massimo della giornata.
     */
    public int getMax() {
        return max;
    }

    /**
     * @return il prezzo minimo della giornata.
     */
    public int getMin() {
        return min;
    }

    /**
     * @return data a cui si riferisce questo TradeDay.
     */
    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return date.toString() + ": "
            + "open " + open/1000.0 + " | "
            + "close " + close/1000.0 + " | "
            + "max " + max/1000.0 + " | "
            + "min " + min/1000.0;
    }
}
