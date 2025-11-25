package be.kdg.java.listeners.http.request.handeler.pathVariable;

import static be.kdg.java.parsing.data.ParseData.parseStringToObject;

public record VariablePathVariableSaver(Class<?> clazz, String name, int index) implements PathVariableSaver {

    @Override
    public boolean fits(String pathPart) {

        var value = pathPart.substring(1, pathPart.length() - 1);
        var pathVariable = parseStringToObject(value);

        var pathClazz= pathVariable.getClass();

        return clazz.equals(pathClazz);
    }

    @Override
    public int getIndex() {
        return index;
    }
}
