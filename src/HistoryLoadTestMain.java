import java.io.IOException;
import java.time.YearMonth;
import java.util.List;

import com.google.common.reflect.TypeToken;

import cross.Persistence;
import cross.history.TradeDay;
import cross.history.TradeHistory;
import cross.transactions.Trade;

public class HistoryLoadTestMain {
    public static void main(String[] args) {
        List<Trade> list;

        try {
            list = Persistence.loadObject(
                "../storicoOrdini.json",
                new TypeToken<List<Trade>>(){}.getType());
        } catch (IOException e) {
            System.err.println("Errore!");
            e.printStackTrace();
            return;
        }

        TradeHistory history = new TradeHistory(list);
        List<TradeDay> month = 
            history.getTradeMonth(YearMonth.of(2024,10));
        
        for(TradeDay day : month) {
            System.out.println(day);
        }
    }
}
