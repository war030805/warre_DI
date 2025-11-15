package be.kdg.java.dependecy;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.interception.InterceptionManager;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.TypeSignature;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public record LionComponentDependencyRelations(MethodInfo methodInfo, List<ComponentMaker> dependencies,
                                               ComponentMaker configuration) implements ComponentMaker {


    private static final Logger logger =Logger.getLogger(LionComponentDependencyRelations.class.getName());
    @Override
    public void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph) {
        dependencies.forEach(dependency -> {
            dependencyGraph.addEdge(getTypeSignature().toString(), dependency.getName());
            dependency.addDependenciesToGraph(dependencyGraph);
        });
    }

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

    public TypeSignature getTypeSignature() {
        return methodInfo.getTypeSignatureOrTypeDescriptor().getResultType();
    }

}
