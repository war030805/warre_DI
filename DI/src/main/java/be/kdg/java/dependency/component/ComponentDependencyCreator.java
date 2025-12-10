package be.kdg.java.dependency.component;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredConstructorInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.dependency.annotations.Autowired;
import be.kdg.java.dependency.exceptions.NotExistsException;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependency.interfaces.InterfaceDependencyRelations;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;

import java.util.HashSet;
import java.util.List;

public class ComponentDependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(ComponentDependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    private final DependencyCreator dependencyCreator;

    public ComponentDependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results, DependencyCreator dependencyCreator) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;
        this.dependencyCreator = dependencyCreator;
    }


    public ComponentMaker makeComponent(AutoWarredClassInfo classInfo, String className, HashSet<String> namesSeen) {
        var dependencies = getConstructorDependencies(classInfo, new HashSet<>(namesSeen));

        var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
        dependencyRelations.put(className, componentDependencyRelations);
        return componentDependencyRelations;
    }

    private List<ComponentMaker> getConstructorDependencies(AutoWarredClassInfo classInfo, HashSet<String> namesSeen) {

        var constructors = getConstructors(classInfo);

        if (constructors.isEmpty()) {
            throw new AutoWarredException(classInfo.name() + " has no available constructors");
        }

        var constructor = constructors.getFirst();

        //MethodParameterInfo
        return constructor.parameterInfosList().stream()
                .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen), p))
                .toList();
    }

    private static List<AutoWarredConstructorInfo> getConstructors(AutoWarredClassInfo classInfo) {
        //MethodInfoList
        var constructors = classInfo.constructors();

        var autoWiredConstructors = constructors.stream()
                .filter(ctorInfo -> ctorInfo.hasAnnotation(Autowired.class))
                .toList();

        //als die meer dan 1 autowired heeft dan mogen er ook niet meer dan 1 normale constructors zijn
        if (autoWiredConstructors.size() > 1 && constructors.size() > 1) {
            throw new UnambiguousInjectionException("there are more than one constructor with @Autowired annotation or more than one constructors");
        }

        if (autoWiredConstructors.size() == 1 && constructors.size() > 1) {
            return autoWiredConstructors;
        }
        return constructors;
    }

    public void makeAllComponents() {
        components.keySet().forEach(className -> {
            dependencyCreator.makeOrGetComponent(className, new HashSet<>());
        });
    }
}
