package cross.comm.requests;

import java.lang.reflect.Type;
import java.util.Map;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class RequestDeserializer implements JsonDeserializer<Request> {
    private final Map<RequestType, Class<? extends Request>> typeMap = Map.of(
        RequestType.login, LoginRequest.class,
        RequestType.logout, LogoutRequest.class,
        RequestType.updateCredentials, UpdateCredentialsRequest.class,
        RequestType.insertLimitOrder, LimitOrderRequest.class,
        RequestType.insertMarketOrder, MarketOrderRequest.class,
        RequestType.insertStopOrder, StopOrderRequest.class,
        RequestType.cancelOrder, CancelOrderRequest.class,
        RequestType.priceAlert, PriceAlertRequest.class,
        RequestType.getPriceHistory, PriceHistoryRequest.class
    );

    @Override
    public Request deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        throws JsonParseException
    {
        JsonObject object = json.getAsJsonObject();
        JsonElement operation = object.get("operation");
        if (operation == null)
            throw new JsonParseException("The request has an unrecognized format");
        
        RequestType type = RequestType.valueOf(operation.getAsString());

        Class<? extends Request> subclass = typeMap.get(type);
        if (subclass == null)
            throw new JsonParseException("Unknown operation: " + type);

        return context.deserialize(json, subclass);
    }
}

