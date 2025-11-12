package be.kdg.java.di;

import be.kdg.java.di.annotations.Autowired;
import be.kdg.java.di.exceptions.AutoWarredException;
import be.kdg.java.di.exceptions.CycleException;
import be.kdg.java.di.exceptions.NotExistsException;
import be.kdg.java.di.exceptions.UnambiguousInjectionException;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ClassInfoList;
import org.jgrapht.alg.cycle.CycleDetector;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleDirectedGraph;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class Storage {
    private final Map<String, ClassInfo> components = new HashMap<>();
    private final Map<String, ComponentDependencyRelations> dependencyRelations = new HashMap<>();

    public Storage(ClassInfoList classInfoList) {
        addAll(classInfoList);
        makeAllDependencies();
        checkForCycle();
    }

    private void addAll(ClassInfoList classInfoList) {
        classInfoList.forEach(classInfo -> {
            components.put(classInfo.getName(), classInfo);
        });
    }

    private void makeAllDependencies() {
        components.keySet().forEach(this::makeOrGetDependencies);
    }

    private ComponentDependencyRelations makeOrGetDependencies(String className) {
        try {
            if (dependencyRelations.containsKey(className)) {
                return dependencyRelations.get(className);
            }

            var classInfo = components.get(className);

            var dependencies=getDependencies(classInfo);

            var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
            dependencyRelations.put(className, componentDependencyRelations);
            return componentDependencyRelations;
        } catch (NullPointerException e) {
            throw new NotExistsException(e, className);
        }
    }

    private List<ComponentDependencyRelations> getDependencies(ClassInfo classInfo) {

        var constructors = classInfo.getConstructorInfo();

        var autoWiredConstructors=constructors.filter(ctorInfo -> ctorInfo.hasAnnotation(Autowired.class));

        //als die meer dan 1 autowired heeft dan mogen er ook niet meer dan 1 normale constructors zijn
        if (autoWiredConstructors.size() >1 && constructors.size() >1) {
            throw new UnambiguousInjectionException("there are more than one constructor with @Autowired annotation or more than one constructors");
        }

        if (constructors.isEmpty()) {
            return List.of();
        }

        var constructor=constructors.getFirst();

        return Arrays.stream(constructor.getParameterInfo())
                .map(p -> makeOrGetDependencies(p.getTypeDescriptor().toString()))
                        .toList();
    }

    public void checkForCycle() {
        var dependencyGraph = new SimpleDirectedGraph<String, DefaultEdge>(DefaultEdge.class);

        components.keySet().forEach(dependencyGraph::addVertex);

        for (ComponentDependencyRelations dependency : dependencyRelations.values()) {
            dependency.addDependenciesToGraph(dependencyGraph);
        }

        var cycleDetector = new CycleDetector<>(dependencyGraph);
        if (cycleDetector.detectCycles()) {
            throw new CycleException("there is a cycle");
        }
    }

    public Object makeObject(String className) {
        try {
            return dependencyRelations.get(className).makeClass();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new AutoWarredException(e);
        }
    }

}
