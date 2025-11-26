package be.kdg.java.dependecy;

public interface ComponentMaker {
    Object makeObject();

    String getName();

    Class<?> loadClass();
}
