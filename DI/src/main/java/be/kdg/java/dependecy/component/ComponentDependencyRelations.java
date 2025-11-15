package be.kdg.java.dependecy.component;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import be.kdg.java.logger.AutoWarredLogger;
import io.github.classgraph.ClassInfo;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public record ComponentDependencyRelations(List<ComponentMaker> dependencies,
                                           ClassInfo classInfo) implements ComponentMaker {

    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(ComponentDependencyRelations.class);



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

        logger.info(String.format("made component %s with dependencies %s", getName(), Arrays.toString(classes)));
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
