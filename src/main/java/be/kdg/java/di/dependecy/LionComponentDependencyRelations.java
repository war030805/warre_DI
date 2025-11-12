package be.kdg.java.di.dependecy;

import be.kdg.java.di.exceptions.AutoWarredException;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.TypeSignature;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class LionComponentDependencyRelations implements ComponentMaker {

    private final MethodInfo methodInfo;
    private final List<ComponentMaker> dependencies;
    private final ComponentMaker configuration;

    public LionComponentDependencyRelations(MethodInfo methodInfo, List<ComponentMaker> dependencies, ComponentMaker configuration) {
        this.methodInfo = methodInfo;
        this.dependencies = dependencies;
        this.configuration = configuration;
    }

    @Override
    public void addDependenciesToGraph(SimpleDirectedGraph<String, DefaultEdge> dependencyGraph) {
        dependencies.forEach(dependency -> {
            dependencyGraph.addEdge(getTypeSignature().toString(), dependency.getName());
            dependency.addDependenciesToGraph(dependencyGraph);
        });
    }

    @Override
    public Object makeObject() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }

        return methodInfo.loadClassAndGetMethod().invoke(configuration.makeObject(), args);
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
