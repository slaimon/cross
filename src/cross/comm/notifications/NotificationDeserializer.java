package cross.comm.notifications;

import java.lang.reflect.Type;
import java.util.Map;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class NotificationDeserializer implements JsonDeserializer<Notification> {
    private final Map<NotificationType, Class<? extends Notification>> typeMap = Map.of(
        NotificationType.closedTrades, ClosedTradesNotification.class,
        NotificationType.failedOrders, FailedOrdersNotification.class,
        NotificationType.priceLevel, PriceNotification.class
    );

    @Override
    public Notification deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        throws JsonParseException
    {
        JsonObject obj = json.getAsJsonObject();
        JsonElement notification = obj.get("notification");
        if (notification == null) {
            throw new JsonParseException("The notification has an unrecognized format");
        }

        NotificationType type = NotificationType.valueOf(notification.getAsString());

        Class<? extends Notification> subclass = typeMap.get(type);
        if (subclass == null) {
            throw new JsonParseException("Unknown notification type: " + type);
        }

        return context.deserialize(json, subclass);
    }
}
