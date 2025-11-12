package be.kdg.java.di;

import io.github.classgraph.ClassInfo;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public record ComponentDependencyRelations(List<ComponentDependencyRelations> dependencies, ClassInfo classInfo) {

    public void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph) {
        dependencies.forEach(dependency -> {
            dependencyGraph.addEdge(classInfo.getName(), dependency.classInfo.getName());
            dependency.addDependenciesToGraph(dependencyGraph);
        });
    }

    public Object makeClass() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeClass();
        }
        var c= classInfo.loadClass();

        if (dependencies.isEmpty()) {
            return c.getDeclaredConstructor().newInstance(args);
        }

        var classes=dependencies.stream()
                .map(d -> d.classInfo.loadClass())
                .toArray(Class[]::new);



        return c.getDeclaredConstructor(classes).newInstance(args);
    }
}
