package be.kdg.java.listeners.http;

public abstract class ContentTypeStorage {
    private static final ThreadLocal<String> storage = new ThreadLocal<>();

    public static void set(String contentType) {
        storage.set(contentType);
    }

    public static String get() {
        return storage.get();
    }
    public static void clear() {
        storage.remove();
    }
}
