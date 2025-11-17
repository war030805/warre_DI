package be.kdg.java.dependecy;

import be.kdg.java.scope.Scopes;

public interface ComponentMaker {
    Object makeObject();

    String getName();

    Class<?> loadClass();

    void destroy(Scopes scopes);
}
