package be.kdg.java.di.dependecy;

import io.github.classgraph.ClassInfo;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public record ComponentDependencyRelations(List<ComponentMaker> dependencies,
                                           ClassInfo classInfo) implements ComponentMaker {

    @Override
    public void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph) {
        dependencies.forEach(dependency -> {
            dependencyGraph.addEdge(classInfo.getName(), dependency.getName());
            dependency.addDependenciesToGraph(dependencyGraph);
        });
    }

    @Override
    public Object makeObject() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }
        var c = classInfo.loadClass();

        if (dependencies.isEmpty()) {
            return c.getDeclaredConstructor().newInstance(args);
        }

        var classes = dependencies.stream()
                .map(ComponentMaker::loadClass)
                .toArray(Class[]::new);


        return c.getDeclaredConstructor(classes).newInstance(args);
    }

    @Override
    public String getName() {
        return classInfo.getName();
    }

    @Override
    public Class<?> loadClass() {
        return classInfo.loadClass();
    }
}
