package cross;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;

public final class Persistence {

    // Questa classe non deve essere istanziata.
    // Lo stesso pattern di costruttore privato e classe final
    // si trova nell'implementazione di java.lang.Math:
    // il motivo è che Java non permette classi statiche top-level.
    private Persistence() {}

    public static <T> T loadObject(String filename, Class<T> classOfT, TypeAdapter<T> adapter)
        throws  IOException,
                JsonSyntaxException
    {
        Gson gson = new GsonBuilder().registerTypeAdapter(classOfT, adapter).create();
        try (JsonReader reader = new JsonReader(new FileReader(filename))) {
            return gson.fromJson(reader, classOfT);
        }
    }

    public static <T> T loadObject(String filename, Class<T> classOfT) 
        throws  IOException,
                JsonSyntaxException
    {
        Gson gson = new Gson();
        try (JsonReader reader = new JsonReader(new FileReader(filename))) {
            return gson.fromJson(reader, classOfT);
        }
    }

    public static void saveObject(String filename, Object object)
        throws IOException
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(object, writer);
        }
    }
}
