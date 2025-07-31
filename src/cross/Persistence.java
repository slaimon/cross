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

    public static <T> T loadObject(String filename, Class<T> classOfT, Gson gson)
        throws IOException
    {
        try (JsonReader reader = new JsonReader(new FileReader(filename))) {
            return gson.fromJson(reader, classOfT);
        }
    }

    public static <T> T loadObject(String filename, Class<T> classOfT, TypeAdapter<T> adapter)
        throws  IOException,
                JsonSyntaxException
    {
        Gson gson = new GsonBuilder().registerTypeAdapter(classOfT, adapter).create();
        return loadObject(filename, classOfT, gson);
    }

    public static <T> T loadObject(String filename, Class<T> classOfT) 
        throws  IOException,
                JsonSyntaxException
    {
        return loadObject(filename, classOfT, new Gson());
    }

    public static void saveObject(String filename, Object object, Gson gson)
        throws IOException
    {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(object, writer);
        }
    }

    public static <T> void saveObject(String filename, T object, Class<T> classOfT, TypeAdapter<T> adapter)
        throws IOException
    {
        Gson gson = new GsonBuilder()
                            .setPrettyPrinting()
                            .registerTypeAdapter(classOfT, adapter)
                            .create();
        saveObject(filename, object, gson);
    }

    public static void saveObject(String filename, Object object)
        throws IOException
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        saveObject(filename, object, gson);
    }
}
