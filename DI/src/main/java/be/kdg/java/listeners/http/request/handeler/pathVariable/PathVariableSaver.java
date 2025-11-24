package be.kdg.java.listeners.http.request.handeler.pathVariable;

public interface PathVariableSaver {
    boolean fits(String pathPart);


    int getIndex();
}
