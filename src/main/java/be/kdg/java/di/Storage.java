package be.kdg.java.di;

import be.kdg.java.di.annotations.Autowired;
import be.kdg.java.di.annotations.Configuration;
import be.kdg.java.di.annotations.Lion;
import be.kdg.java.di.dependecy.ComponentDependencyRelations;
import be.kdg.java.di.dependecy.ComponentMaker;
import be.kdg.java.di.dependecy.LionComponentDependencyRelations;
import be.kdg.java.di.exceptions.AutoWarredException;
import be.kdg.java.di.exceptions.CycleException;
import be.kdg.java.di.exceptions.NotExistsException;
import be.kdg.java.di.exceptions.UnambiguousInjectionException;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.MethodInfo;
import org.jgrapht.alg.cycle.CycleDetector;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Storage {
    private final ComponentStorage components = new ComponentStorage();
    private final ComponentStorage configurations = new ComponentStorage();

    private final Map<String, ComponentMaker> dependencyRelations = new HashMap<>();

    public Storage(ClassInfoList classInfoList) {
        addAll(classInfoList);
        makeAllDependencies();
        checkForCycle();
    }

    private void addAll(ClassInfoList classInfoList) {
        components.addAll(classInfoList);
        configurations.addAll(classInfoList.filter(f -> f.hasAnnotation(Configuration.class)));
    }

    private void makeAllDependencies() {
        components.keySet().forEach(this::makeOrGetDependencies);
        try {

        }catch (CycleException e) {
//            throw new CycleException("er is een cycle", e);
        }
    }


    private ComponentMaker makeOrGetDependencies(String className) {
        try {
            if (dependencyRelations.containsKey(className)) {
                return dependencyRelations.get(className);
            }

            var classInfo = components.get(className);

            //het kan zijn dat het dan een lion is
            if (classInfo == null) {
                return makeLionComponent(className);
            }
            var dependencies = getConstructorDependencies(classInfo);

            var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
            dependencyRelations.put(className, componentDependencyRelations);
            return componentDependencyRelations;
        } catch (StackOverflowError e) {
            throw new CycleException("er is een cycle voor "+ className, e);
        }
    }



    private ComponentMaker makeLionComponent(String className) {
        for (var c : configurations.values()) {

            var methods= c.getDeclaredMethodInfo().filter(f -> f.hasAnnotation(Lion.class));

            for (MethodInfo method : methods) {
                var mClassName = method.getTypeSignatureOrTypeDescriptor().getResultType().toString();
                if (!mClassName.equals(className)) {
                    continue;
                }

                var dependencies = Arrays.stream(method.getParameterInfo())
                        .map(p -> makeOrGetDependencies(p.getTypeDescriptor().toString()))
                        .toList();

                var configuration = makeOrGetDependencies(c.getName());

                var lc= new LionComponentDependencyRelations(method, dependencies, configuration);
                dependencyRelations.put(className, lc);
                return lc;
            }
        }

        throw new NotExistsException(className);

    }

    private List<ComponentMaker> getConstructorDependencies(ClassInfo classInfo) {

        var constructors = classInfo.getConstructorInfo();

        var autoWiredConstructors = constructors.filter(ctorInfo -> ctorInfo.hasAnnotation(Autowired.class));

        //als die meer dan 1 autowired heeft dan mogen er ook niet meer dan 1 normale constructors zijn
        if (autoWiredConstructors.size() > 1 && constructors.size() > 1) {
            throw new UnambiguousInjectionException("there are more than one constructor with @Autowired annotation or more than one constructors");
        }

        if (constructors.isEmpty()) {
            return List.of();
        }

        var constructor = constructors.getFirst();

        return Arrays.stream(constructor.getParameterInfo())
                .map(p -> makeOrGetDependencies(p.getTypeSignatureOrTypeDescriptor().toString()))
                .toList();
    }

    public void checkForCycle() {
        var dependencyGraph = new SimpleDirectedGraph<String, DefaultEdge>(DefaultEdge.class);

        dependencyRelations.keySet().forEach(dependencyGraph::addVertex);

        for (ComponentMaker dependency : dependencyRelations.values()) {
            dependency.addDependenciesToGraph(dependencyGraph);
        }

        var cycleDetector = new CycleDetector<>(dependencyGraph);
        if (cycleDetector.detectCycles()) {
            throw new CycleException("there is a cycle");
        }
    }

    public Object makeObject(String className) {
        try {
            return dependencyRelations.get(className).makeObject();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException |
                 InvocationTargetException e) {
            throw new AutoWarredException(e);
        }
    }

}
