package cross.server;

import java.io.IOException;
import java.util.Map;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public class UserBookAdapter extends TypeAdapter<UserBook> {
    private ServerConfig config;
    private Gson gson;

    public UserBookAdapter(ServerConfig config) {
        this.config = config;
        this.gson = new Gson();
    }

    public UserBook read(JsonReader reader)
        throws IOException
    {
        Map<String, HashedPassword> users =
            gson.fromJson(
                reader,
                new TypeToken<Map<String, HashedPassword>>(){}.getType()
            );
        
        return new UserBook(users, config);
    }

    public void write(JsonWriter writer, UserBook book)
        throws IOException
    {
        if (book == null) {
            writer.nullValue();
            return;
        }

        Map<String, HashedPassword> users = book.getData();
        writer.value(
            gson.toJson(
                users,
                new TypeToken<Map<String, HashedPassword>>(){}.getType()
            )
        );
    }
}
