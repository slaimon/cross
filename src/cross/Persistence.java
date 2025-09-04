package cross;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Type;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;

/**
 * Classe statica a cui è delegato l'accesso ai file.
 * Offre metodi per caricare oggetti da file .json oppure salvarli.
 */
public final class Persistence {

    // Questa classe non deve essere istanziata.
    // Lo stesso pattern di costruttore privato e classe final
    // si trova nell'implementazione di java.lang.Math:
    // il motivo è che Java non permette classi statiche top-level.
    private Persistence() {}

    /**
     * Carica un oggetto da file.
     * @param filename nome del file.
     * @param classOfT classe dell'oggetto da caricare.
     * @param gson dispositivo Gson da utilizzare.
     * @return l'oggetto caricato.
     * @throws IOException se ci sono errori nella lettura da file.
     */
    public static <T> T loadObject(String filename, Class<T> classOfT, Gson gson)
        throws IOException
    {
        try (JsonReader reader = new JsonReader(new FileReader(filename))) {
            return gson.fromJson(reader, classOfT);
        }
    }

    /**
     * Carica un oggetto da file.
     * @param filename nome del file.
     * @param classOfT classe dell'oggetto da caricare.
     * @param adapter adattatore da utilizzare per la classe.
     * @return l'oggetto caricato.
     * @throws IOException se ci sono errori nella lettura da file.
     * @throws JsonSyntaxException se la sintassi del file è errata.
     */
    public static <T> T loadObject(String filename, Class<T> classOfT, TypeAdapter<T> adapter)
        throws  IOException,
                JsonSyntaxException
    {
        Gson gson = new GsonBuilder().registerTypeAdapter(classOfT, adapter).create();
        return loadObject(filename, classOfT, gson);
    }

    /**
     * Carica un oggetto da file.
     * @param filename nome del file.
     * @param type tipo dinamico dell'oggetto da caricare.
     * @return l'oggetto caricato.
     * @throws IOException se ci sono errori nella lettura del file.
     * @throws JsonSyntaxException se la sintassi del file è errata.
     */
    public static <T> T loadObject(String filename, Type type)
        throws  IOException,
                JsonSyntaxException
    {
        try (JsonReader reader = new JsonReader(new FileReader(filename))) {
            return (new Gson()).fromJson(reader, type);
        }
    }

    /**
     * Carica un oggetto da file.
     * @param filename nome del file.
     * @param classOfT classe dell'oggetto da caricare.
     * @return l'oggetto caricato.
     * @throws IOException se ci sono errori nella lettura da file.
     * @throws JsonSyntaxException se la sintassi del file è errata.
     */
    public static <T> T loadObject(String filename, Class<T> classOfT) 
        throws  IOException,
                JsonSyntaxException
    {
        return loadObject(filename, classOfT, new Gson());
    }

    /**
     * Serializza un oggetto su file.
     * @param filename nome del file.
     * @param object oggetto da serializzare.
     * @param gson dispositivo Gson da utilizzare.
     * @throws IOException se ci sono errori nella scrittura del file.
     */
    public static void saveObject(String filename, Object object, Gson gson)
        throws IOException
    {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(object, writer);
        }
    }

    /**
     * Serializza un oggetto su file.
     * @param filename nome del file.
     * @param object oggetto da serializzare.
     * @param classOfT classe dell'oggetto.
     * @param adapter adattatore da utilizzare per la classe.
     * @throws IOException se ci sono errori nella scrittura del file.
     */
    public static <T> void saveObject(String filename, T object, Class<T> classOfT, TypeAdapter<T> adapter)
        throws IOException
    {
        Gson gson = new GsonBuilder()
                            .setPrettyPrinting()
                            .registerTypeAdapter(classOfT, adapter)
                            .create();
        saveObject(filename, object, gson);
    }

    /**
     * Serializza un oggetto su file.
     * @param filename nome del file.
     * @param object oggetto da serializzare.
     * @throws IOException se ci sono errori nella scrittura del file.
     */
    public static void saveObject(String filename, Object object)
        throws IOException
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        saveObject(filename, object, gson);
    }
}
