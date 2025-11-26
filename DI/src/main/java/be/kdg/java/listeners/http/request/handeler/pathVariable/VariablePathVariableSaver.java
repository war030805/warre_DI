package be.kdg.java.listeners.http.request.handeler.pathVariable;

import static be.kdg.java.parsing.data.ParseData.parseToType;

public record VariablePathVariableSaver(Class<?> clazz, String name, int index) implements PathVariableSaver {

    @Override
    public boolean fits(String pathPart) {
        try {
            parseToType(pathPart, clazz);
            return true;
        }  catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public int getIndex() {
        return index;
    }
}
