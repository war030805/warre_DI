package be.kdg.java.parsing.data;

import java.util.UUID;

public abstract class ParseData {
    public static Object parseStringToObject(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {}

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {}

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {}
        // try UUID
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ignored) {}

        // fallback => string
        return value;
    }
}
