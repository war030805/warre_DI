package be.kdg.java.dependecy.lion;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.scope.Scopes;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.TypeSignature;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public record LionComponentDependencyRelations(MethodInfo methodInfo, List<ComponentMaker> dependencies,
                                               ComponentMaker configuration) implements ComponentMaker {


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
            var confO=configuration.makeObject();
            var o= methodInfo.loadClassAndGetMethod().invoke(confO, args);
            return InterceptionManager.addIntercept(o, classes, args);
        }  catch (IllegalAccessException | InvocationTargetException e) {
            throw new AutoWarredException(e);
        }


    }

    @Override
    public String getName() {
        return getTypeSignature().toString();
    }

    @Override
    public Class<?> loadClass() {
        return methodInfo.loadClassAndGetMethod().getReturnType();
    }

    @Override
    public void destroy(Scopes scopes) {
        dependencies.forEach(c -> c.destroy(scopes));
    }

    public TypeSignature getTypeSignature() {
        return methodInfo.getTypeSignatureOrTypeDescriptor().getResultType();
    }

}
