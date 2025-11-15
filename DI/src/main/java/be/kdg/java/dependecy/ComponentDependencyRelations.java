package be.kdg.java.dependecy;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import io.github.classgraph.ClassInfo;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public record ComponentDependencyRelations(List<ComponentMaker> dependencies,
                                           ClassInfo classInfo) implements ComponentMaker {

    private static final Logger logger = Logger.getLogger(ComponentDependencyRelations.class.getName());

    @Override
    public void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph) {
        dependencies.forEach(dependency -> {
            dependencyGraph.addEdge(classInfo.getName(), dependency.getName());
            dependency.addDependenciesToGraph(dependencyGraph);
        });
    }

    @Override
    public Object makeObject() {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }
        var c = classInfo.loadClass();

        var classes = dependencies.stream()
                .map(ComponentMaker::loadClass)
                .toArray(Class[]::new);

        logger.info(String.format("made component %s with dependencies %s", getName(), Arrays.toString(args)));
        if (dependencies.isEmpty()) {
            try {
                var o = c.getDeclaredConstructor().newInstance(args);
                return InterceptionManager.addIntercept(o, classes, args);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException e) {
                throw new AutoWarredException(e);
            }

        }



        try {
            var o = c.getDeclaredConstructor(classes).newInstance(args);
            return InterceptionManager.addIntercept(o, classes, args);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new AutoWarredException(e);
        }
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
