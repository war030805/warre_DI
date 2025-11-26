package be.kdg.java.listeners.http.request.handeler.pathVariable;

public record VariablePathVariableSaver(Class<?> clazz, String name, int index) implements PathVariableSaver {

    @Override
    public boolean fits(String pathPart) {
        try {
            clazz.cast(pathPart);
            return true;
        } catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public int getIndex() {
        return index;
    }
}
