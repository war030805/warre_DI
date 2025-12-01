package be.kdg.java.dependecy.lion;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.dependecy.exceptions.ObjectCreationException;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.value.ValueStorage;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public record LionComponentDependencyRelations(
        AutoWarredMethodInfo methodInfo,
        List<ComponentMaker> dependencies,
        ComponentMaker configuration,
        AutoWarredClassInfo returnClass
) implements ComponentMaker {


    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(LionComponentDependencyRelations.class);


    @Override
    public Object makeObject() {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }

        var classes = dependencies.stream()
                .map(ComponentMaker::loadClass)
                .toArray(Class[]::new);

        logger.info(String.format("made component %s with dependencies %s", getName(), Arrays.toString(args)));
        try {
            var confO = configuration.makeObject();
            //Method
            var o = methodInfo.method().invoke(confO, args);


            ValueStorage.setValues(o,returnClass);
            return InterceptionManager.addIntercept(o, classes, args, returnClass);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new ObjectCreationException(e);
        }


    }

    @Override
    public String getName() {
        return methodInfo.returnTypeStr();
    }

    @Override
    public Class<?> loadClass() {
        return methodInfo.method().getReturnType();
    }

    @Override
    public AutoWarredClassInfo getClassInfo() {
        return returnClass;
    }

}
