package cross.history;

import java.io.IOException;
import java.util.List;

import com.google.common.reflect.TypeToken;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.google.gson.Gson;

import cross.transactions.Trade;

public class TradeHistoryAdapter extends TypeAdapter<TradeHistory> {
    private final Gson gson;

    public TradeHistoryAdapter() {
        this.gson = new Gson();
    }

    public TradeHistoryAdapter(Gson gson) {
        this.gson = gson;
    }

    @Override
    public void write(JsonWriter out, TradeHistory value) throws IOException {
        // Serializza soltanto la lista delle transazioni
        List<Trade> trades = value.getAllTrades();
        gson.toJson(trades, new TypeToken<List<Trade>>(){}.getType(), out);
    }

    @Override
    public TradeHistory read(JsonReader in) throws IOException {
        // Deserializza la lista delle transazioni e costruisce un nuovo TradeHistory
        List<Trade> trades = gson.fromJson(in, new TypeToken<List<Trade>>(){}.getType());
        return new TradeHistory(trades);
    }
}
