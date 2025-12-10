package be.kdg.java.dependency;

import be.kdg.java.classInfo.AutoWarredParameterInfo;
import be.kdg.java.dependency.component.ComponentDependencyCreator;
import be.kdg.java.dependency.exceptions.CycleException;
import be.kdg.java.dependency.interfaces.InterfaceDependencyCreator;
import be.kdg.java.dependency.lazy.Lazy;
import be.kdg.java.dependency.lazy.LazyComponentDependencyRelations;
import be.kdg.java.dependency.lion.LionDependencyCreator;
import be.kdg.java.dependency.list.DependencyListCreator;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ScanResult;

import java.util.HashSet;

public class DependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(DependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    private final DependencyListCreator dependencyListCreator;
    private final LionDependencyCreator lionDependencyCreator;
    private final InterfaceDependencyCreator interfaceDependencyCreator;
    private final ComponentDependencyCreator componentDependencyCreator;

    public DependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;

        this.dependencyListCreator = new DependencyListCreator(components, configurations, dependencyRelations, results, this);
        this.lionDependencyCreator = new LionDependencyCreator(components, configurations, dependencyRelations, results, this);
        this.interfaceDependencyCreator = new InterfaceDependencyCreator(components, configurations, dependencyRelations, results, this);
        this.componentDependencyCreator = new ComponentDependencyCreator(components, configurations, dependencyRelations, results, this);
    }

    public void makeAllDependencies() {
        lionDependencyCreator.makeAllLionComponents();
        interfaceDependencyCreator.makeAllInterfaceComponents();
        componentDependencyCreator.makeAllComponents();
    }

    public ComponentMaker makeOrGetComponent(String className, HashSet<String> namesSeen) {
        if (dependencyRelations.containsKey(className)) {
            lionDependencyCreator.checkDoubleDependency(className);
            return dependencyRelations.getOne(className);
        }

        if (namesSeen.contains(className)) {
            throw new CycleException("there is a cycle for" + className);
        }
        namesSeen.add(className);
        var classInfo = components.getOne(className);

        //het kan zijn dat het dan een lion is
        if (classInfo == null) {
            return makeOrGetOtherComponent(className, namesSeen);
        }
        return componentDependencyCreator.makeComponent(classInfo, className, namesSeen);
    }


    private ComponentMaker makeOrGetOtherComponent(String className, HashSet<String> namesSeen) {
        var componentMaker = lionDependencyCreator.makeLionComponent(className, namesSeen);
        if (componentMaker != null) {
            return componentMaker;
        }
        return interfaceDependencyCreator.makeInterfaceComponent(className, namesSeen);
    }

    public ComponentMaker makeOrGetComponentFromParameter(String className, HashSet<String> namesSeen, AutoWarredParameterInfo parameterInfo) {
        ComponentMaker component;
        if (parameterInfo.isCollection()) {
            component = dependencyListCreator.createAllComponents(namesSeen, parameterInfo);
        } else {
            component = makeOrGetComponent(className, namesSeen);
        }

        if (parameterInfo.hasAnnotation(Lazy.class)) {
            return new LazyComponentDependencyRelations(component);
        }
        return component;
    }
}
