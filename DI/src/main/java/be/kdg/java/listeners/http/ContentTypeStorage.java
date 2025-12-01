package be.kdg.java.listeners.http;

public abstract class ContentTypeStorage {
    private static final ThreadLocal<MediaType> storage = new ThreadLocal<>();

    public static void set(MediaType contentType) {
        storage.set(contentType);
    }

    public static MediaType get() {
        return storage.get();
    }
    public static void clear() {
        storage.remove();
    }
}
