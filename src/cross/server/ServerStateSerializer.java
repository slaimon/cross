package cross.server;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

/**
 * Serializza ServerState omettendo il campo oldHistory
 */
public class ServerStateSerializer implements JsonSerializer<ServerState> {
	@Override
	public JsonElement serialize(ServerState src, Type typeOfSrc, JsonSerializationContext context) {
		JsonObject obj = new JsonObject();
		obj.add("userbook", context.serialize(src.getUserBook()));
		obj.add("orderbook", context.serialize(src.getOrderBook()));
		obj.add("priceAlerts", context.serialize(src.getPriceAlerts()));
		return obj;
	}
}
