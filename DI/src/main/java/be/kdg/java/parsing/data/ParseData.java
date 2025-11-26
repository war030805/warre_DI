package be.kdg.java.parsing.data;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.*;

public abstract class ParseData {
    public static Object parseToType(String value, Class<?> type) {
        if (type == int.class || type == Integer.class) {
            return Integer.parseInt(value);
        }
        if (type == long.class || type == Long.class) {
            return Long.parseLong(value);
        }
        if (type == double.class || type == Double.class) {
            return Double.parseDouble(value);
        }
        if (type == float.class || type == Float.class) {
            return Float.parseFloat(value);
        }
        if (type == UUID.class) {
            return UUID.fromString(value);
        }
        if (type == String.class) {
            return value;
        }

        if (type == boolean.class || type == Boolean.class) {
            return Boolean.parseBoolean(value);
        }

        if (type == Date.class) {
            return value;
        }
        return waitForFinal(value, type);
    }

    private static Object waitForFinal(String value, Class<?> type) {
        try (var executor = Executors.newSingleThreadExecutor()) {
            Future<Object> future = executor.submit(() -> type.cast(value));

            try {
                return future.get(100, TimeUnit.MILLISECONDS); // wacht max 100ms
                // succes, result gebruiken
            } catch (TimeoutException e) {
                throw new ClassCastException(e.getMessage());
                // taak duurde langer dan 100ms
            } catch (InterruptedException e) {
                // thread werd geïnterrupt
                throw new ClassCastException(e.getMessage());
            } catch (ExecutionException e) {
                // taak zelf gooide een exception
                throw new ClassCastException(e.getMessage());
            }
        }
    }
}
