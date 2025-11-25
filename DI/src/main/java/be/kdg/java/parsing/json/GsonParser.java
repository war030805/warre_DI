package be.kdg.java.parsing.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;

public abstract class GsonParser {
    public static String getJson(Object o) {
        Gson gson = getGson();
        return gson.toJson(o);
    }
    private static Gson getGson() {
        GsonBuilder builder = new GsonBuilder();
        builder.setPrettyPrinting();
        builder.registerTypeAdapter(LocalDate.class,new LocalDateGsonAdapter());
        return builder.create();
    }
    public static Object readJson(String data, Class<?> clazz) {
        Gson gson = getGson();
        return gson.fromJson(data, clazz);
    }
}
