package cross.history;

import java.lang.reflect.Type;
import java.util.List;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import cross.transactions.Trade;

public class TradeHistoryDeserializer implements JsonDeserializer<TradeHistory> {
    @Override
    public TradeHistory deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        throws JsonParseException
    {
        Type listType = new TypeToken<List<Trade>>(){}.getType();
        List<Trade> trades = context.deserialize(json, listType);
        return new TradeHistory(trades);
    }
}
