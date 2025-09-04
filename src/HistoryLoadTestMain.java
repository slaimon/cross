import java.io.IOException;
import java.util.List;

import com.google.common.reflect.TypeToken;

import cross.Persistence;
import cross.transactions.Trade;

public class HistoryLoadTestMain {
    public static void main(String[] args) {
        List<Trade> history;

        try {
            history = Persistence.loadObject(
                "../storicoOrdini.json",
                new TypeToken<List<Trade>>(){}.getType());
        } catch (IOException e) {
            System.err.println("Errore!");
            e.printStackTrace();
            return;
        }

        for (Trade t : history) {
            System.out.println(t);
        }
    }
}
