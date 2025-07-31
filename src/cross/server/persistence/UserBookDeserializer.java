package cross.server.persistence;

import java.lang.reflect.Type;
import java.util.Map;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import cross.server.ServerConfig;
import cross.server.UserBook;
import cross.server.security.HashedPassword;

/**
 * Adattatore per la deserializzazione di uno UserBook.
 */
public class UserBookDeserializer implements JsonDeserializer<UserBook> {
    private final ServerConfig config;

    /**
     * Crea un adattatore per istanziare uno UserBook serializzato usando la configurazione data.
     * @param config configurazione da usare per il nuovo UserBook.
     */
    public UserBookDeserializer(ServerConfig config) {
        this.config = config;
    }

    @Override
    public UserBook deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        throws JsonParseException
    {
        JsonObject object = json.getAsJsonObject();
        JsonElement data = object.get("users");
        Map<String,HashedPassword> users =
            context.deserialize(data, new TypeToken<Map<String,HashedPassword>>(){}.getType());
        return new UserBook(users, config);
    }
}
