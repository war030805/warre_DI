package be.kdg.java.dependecy;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredConstructorInfo;
import be.kdg.java.classInfo.AutoWarredParameterInfo;
import be.kdg.java.dependecy.annotations.Autowired;
import be.kdg.java.dependecy.component.ComponentDependencyRelations;
import be.kdg.java.dependecy.exceptions.CycleException;
import be.kdg.java.dependecy.exceptions.NotExistsException;
import be.kdg.java.dependecy.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependecy.inteface.InterfaceComponentDependencyRelations;
import be.kdg.java.dependecy.lazy.Lazy;
import be.kdg.java.dependecy.lazy.LazyComponentDependencyRelations;
import be.kdg.java.dependecy.lion.Lion;
import be.kdg.java.dependecy.lion.LionComponentDependencyRelations;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;

import java.util.HashSet;
import java.util.List;

public class DependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(DependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    public final DependencyListCreator dependencyListCreator;

    public DependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;

        this.dependencyListCreator = new DependencyListCreator(components, configurations, dependencyRelations, results, this);
    }

    public void makeAllDependencies() {
        makeLionComponents();

        components.keySet().forEach(className -> {
            makeOrGetComponent(className, new HashSet<>());
        });

    }

    public ComponentMaker makeOrGetComponent(String className, HashSet<String> namesSeen) {
        if (dependencyRelations.containsKey(className)) {
            return dependencyRelations.getOne(className);
        }

        if (namesSeen.contains(className)) {
            throw new CycleException("er is een cycle voor " + className);
        }
        namesSeen.add(className);
        var classInfo = components.getOne(className);

        //het kan zijn dat het dan een lion is
        if (classInfo == null) {
            return makeOrGetOtherComponent(className, namesSeen);
        }
        var dependencies = getConstructorDependencies(classInfo, new HashSet<>(namesSeen));

        var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
        dependencyRelations.put(className, componentDependencyRelations);
        return componentDependencyRelations;
    }


    private ComponentMaker makeOrGetOtherComponent(String className, HashSet<String> namesSeen) {
        var componentMaker = makeLionComponent(className, namesSeen);
        if (componentMaker != null) {
            return componentMaker;
        }
        return makeInterfaceComponent(className, namesSeen);
    }


    private List<ComponentMaker> getConstructorDependencies(AutoWarredClassInfo classInfo, HashSet<String> namesSeen) {

        var constructors = getConstructors(classInfo);

        if (constructors.isEmpty()) {
            throw new AutoWarredException(classInfo.name() + " has no available constructors");
        }

        var constructor = constructors.getFirst();

        //MethodParameterInfo
        return constructor.parameterInfosList().stream()
                .map(p -> makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen), p))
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

    public ComponentMaker makeLionComponent(String className,HashSet<String> namesSeen) {
        for (var c : configurations.getAllValues()) {

            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var mClassName = method.returnTypeStr();
                if (!mClassName.equals(className)) {
                    continue;
                }

                var dependencies = method.parameterInfos().stream()
                        .map(p -> makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen),p))
                        .toList();

                var configuration = makeOrGetComponent(c.name(), new HashSet<>(namesSeen));

                var classInfo = AutoWarredClassInfo.create(results.getClassInfo(className));
                var lionComponentDependencyRelations= new LionComponentDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(className, lionComponentDependencyRelations);
                return lionComponentDependencyRelations;
            }
        }
        return null;
    }
    private ComponentMaker makeInterfaceComponent(String name, HashSet<String> namesSeen) {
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
        var component=makeOrGetComponent(interfaceImplementedClass.getName(), new HashSet<>(namesSeen));
        var interfaceComponentDependencyRelations= new InterfaceComponentDependencyRelations(component, interfaceClassInfo);
        dependencyRelations.put(name, interfaceComponentDependencyRelations);
        return interfaceComponentDependencyRelations;
    }

    public void makeLionComponents() {
        for (var c : configurations.getAllValues()) {
            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var className = method.returnTypeStr();

                if (dependencyRelations.containsByMethodAndConfiguration(method, c)) {
                    continue;
                }
                var dependencies = method.parameterInfos().stream()
                        .map(p -> makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(),p))
                        .toList();

                var configuration = makeOrGetComponent(c.name(), new HashSet<>());
                var gitHubClassInfo= results.getClassInfo(className);

                AutoWarredClassInfo classInfo;
                if (gitHubClassInfo == null) {
                    classInfo= dependencyRelations.getOne(className).getClassInfo();
                } else {
                    classInfo = AutoWarredClassInfo.create(gitHubClassInfo);
                }

                var lionComponentDependencyRelations= new LionComponentDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(className, lionComponentDependencyRelations);
            }
        }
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
