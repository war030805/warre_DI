package be.kdg.java.listeners.http.request.handeler.pathVariable;

public record StringPathVariableSaver(String pathPart, int index) implements PathVariableSaver {

    @Override
    public boolean fits(String pathPart) {
        return this.pathPart.equals(pathPart);
    }

    @Override
    public int getIndex() {
        return index;
    }


}
