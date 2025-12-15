package be.kdg.java.dependency.lion;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.exceptions.ObjectCreationException;
import be.kdg.java.interception.InterceptionManager;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.value.ValueStorage;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public record LionDependencyRelations(
        AutoWarredMethodInfo methodInfo,
        List<ComponentMaker> dependencies,
        ComponentMaker configuration,
        AutoWarredClassInfo returnClass
) implements ComponentMaker {


    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(LionDependencyRelations.class);


    @Override
    public Object makeObject() {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }

        var classes = dependencies.stream()
                .map(ComponentMaker::loadClass)
                .toArray(Class[]::new);


        try {
            var confO = configuration.makeObject();
            //Method
            var o = methodInfo.method().invoke(confO, args);


            ValueStorage.setValues(o,returnClass);
            o= InterceptionManager.addIntercept(o, classes, args, returnClass);

            logger.info(String.format("made component %s with dependencies %s", getName(), Arrays.toString(args)));

            return o;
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
