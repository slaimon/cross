package cross;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public final class Persistence {

    // Questa classe non deve essere istanziata.
    // Lo stesso pattern di costruttore privato e classe final
    // si trova nell'implementazione di java.lang.Math:
    // il motivo è che Java non permette classi statiche top-level.
    private Persistence() {}

    private static final Gson gson = new Gson();

    public static <T> T load(String filename, Class<T> classOfT) 
        throws  IOException,
                JsonSyntaxException
    {
        try (InputStream file = new FileInputStream(filename)) {
            String data = String.valueOf(file.readAllBytes());
            return gson.fromJson(data, classOfT);
        }
    }

    public static void save(String filename, Object object)
        throws IOException
    {
        try (OutputStream file = new FileOutputStream(filename)) {
            String data = gson.toJson(object);
            file.write(data.getBytes());
        }
    }
}
