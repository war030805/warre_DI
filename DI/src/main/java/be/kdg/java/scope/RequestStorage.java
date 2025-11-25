package be.kdg.java.scope;

public abstract class RequestStorage {
    private static final ThreadLocal<SingletonStorage> storage = new ThreadLocal<>();

    public static void add(Object obj, Class<?> clazz) {
        var singleton = storage.get();
        if (singleton == null) {
            singleton = new SingletonStorage();
        }
        singleton.put(clazz, obj);
        storage.set(singleton);
    }

    public static Object get(Class<?> clazz) {
        var singleton = storage.get();
        if (singleton == null) {
            return null;
        }
        return singleton.get(clazz);
    }
    public static void remove() {
        storage.remove();
    }
}
