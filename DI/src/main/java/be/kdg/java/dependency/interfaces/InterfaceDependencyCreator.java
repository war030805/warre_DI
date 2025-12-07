package be.kdg.java.dependency.interfaces;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.dependency.annotations.Autowired;
import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.dependency.exceptions.NotExistsException;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;

import java.util.HashSet;

public class InterfaceDependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(InterfaceDependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    private final DependencyCreator dependencyCreator;

    public InterfaceDependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results, DependencyCreator dependencyCreator) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;
        this.dependencyCreator = dependencyCreator;
    }

    public ComponentMaker makeInterfaceComponent(String name, HashSet<String> namesSeen) {
        var interfaceClassInfo = AutoWarredClassInfo.create(results.getClassInfo(name));
        var classes=results.getClassesImplementing(name);

        if (classes.isEmpty()) {
            throw new NotExistsException("there is no class that implements with name " + name);
        }

        var autowired=classes.filter(c -> c.hasAnnotation(Autowired.class));
        if (autowired.isEmpty() && classes.size() > 1) {
            throw new UnambiguousInjectionException("there are to manny class that implements with name " + name);
        }

        ClassInfo interfaceImplementedClass;
        if (classes.size() > 1) {
            interfaceImplementedClass = autowired.getFirst();
        } else {
            interfaceImplementedClass = classes.getFirst();
        }
        //die gaat die zowizo vinden
        var component=dependencyCreator.makeOrGetComponent(interfaceImplementedClass.getName(), new HashSet<>(namesSeen));
        var interfaceComponentDependencyRelations= new InterfaceDependencyRelations(component, interfaceClassInfo);
        dependencyRelations.put(name, interfaceComponentDependencyRelations);
        return interfaceComponentDependencyRelations;
    }

    public void makeAllInterfaceComponents() {
        var interfaces=results.getAllInterfacesAndAnnotations()
                        .filter(c -> !c.isAnnotation());

        interfaces.forEach(interfaceClassInfoGitHub -> {

            var classes=results.getClassesImplementing(interfaceClassInfoGitHub.getName());


            var components=classes.stream()
                    .filter(classInfo -> classInfo.hasAnnotation(Component.class))
                    .map(AutoWarredClassInfo::create)
                    .toList();

            if (components.isEmpty()) {
                return;
            }
            var interfaceClassInfo = AutoWarredClassInfo.create(interfaceClassInfoGitHub);

            for (var componentClassInfo: components) {
                if (dependencyRelations.containsByInterfaceAndClass(interfaceClassInfo, componentClassInfo)) {
                    continue;
                }
                var component=dependencyCreator.makeOrGetComponent(componentClassInfo.name(), new HashSet<>());
                var interfaceComponentDependencyRelations= new InterfaceDependencyRelations(component, interfaceClassInfo);
                dependencyRelations.put(interfaceClassInfo.name(), interfaceComponentDependencyRelations);
            }
        });
    }
}
