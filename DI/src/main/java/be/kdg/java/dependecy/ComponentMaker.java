package be.kdg.java.dependecy;

import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;

public interface ComponentMaker {

    void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph);
    Object makeObject() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException;

    String getName();

    Class<?> loadClass();

    default void addInterception() {

    }
}
