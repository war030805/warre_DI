package be.kdg.java.listeners.http.request.handeler.pathVariable;

import java.util.UUID;

public record VariablePathVariableSaver(Class<?> clazz, String name, int index) implements PathVariableSaver {

    @Override
    public boolean fits(String pathPart) {

        var value = pathPart.substring(1, pathPart.length() - 1);
        var pathVariable = parsePathVariable(value);

        var pathClazz= pathVariable.getClass();

        return clazz.equals(pathClazz);
    }

    @Override
    public int getIndex() {
        return index;
    }

    public static Object parsePathVariable(String value) {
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
