package be.kdg.java.dependecy.component;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.scope.ScopeManager;
import be.kdg.java.scope.Scopes;
import io.github.classgraph.ClassInfo;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public record ComponentDependencyRelations(List<ComponentMaker> dependencies,
                                           ClassInfo classInfo) implements ComponentMaker {

    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(ComponentDependencyRelations.class);



    @Override
    public Object makeObject() {
        Object o= ScopeManager.get(loadClass());
        if (o != null) {
            return o;
        }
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
                o = c.getDeclaredConstructor().newInstance(args);
                o= InterceptionManager.addIntercept(o, classes, args);

                ScopeManager.add(o,loadClass());
                return o;
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException e) {
                throw new AutoWarredException(e);
            }

        }



        try {
            o = c.getDeclaredConstructor(classes).newInstance(args);
            o= InterceptionManager.addIntercept(o, classes, args);

            ScopeManager.add(o, loadClass());
            return o;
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

    @Override
    public void destroy(Scopes scopes) {
        ScopeManager.destroy(scopes, loadClass());

        dependencies.forEach(c -> c.destroy(scopes));
    }
}
