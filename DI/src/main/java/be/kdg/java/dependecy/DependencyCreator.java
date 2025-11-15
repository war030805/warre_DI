package be.kdg.java.dependecy;

import be.kdg.java.annotations.Autowired;
import be.kdg.java.annotations.Lion;
import be.kdg.java.dependecy.component.ComponentDependencyRelations;
import be.kdg.java.dependecy.inteface.InterfaceComponentDependencyRelations;
import be.kdg.java.dependecy.lion.LionComponentDependencyRelations;
import be.kdg.java.exceptions.CycleException;
import be.kdg.java.exceptions.NotExistsException;
import be.kdg.java.exceptions.UnambiguousInjectionException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.MethodInfoList;
import io.github.classgraph.ScanResult;

import java.util.Arrays;
import java.util.List;

public class DependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(DependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;



    public DependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;
    }

    public void makeAllDependencies() {
        components.keySet().forEach(className -> {
            try {
                makeOrGetComponent(className);
            } catch (StackOverflowError e) {
                logger.error("Stack overflow", e);
                throw new CycleException("er is een cycle voor " + className, e);
            }
        });

    }

    public ComponentMaker makeOrGetComponent(String className) {
        if (dependencyRelations.containsKey(className)) {
            return dependencyRelations.get(className);
        }

        var classInfo = components.get(className);

        //het kan zijn dat het dan een lion is
        if (classInfo == null) {
            return makeOrGetOtherComponent(className);
        }
        var dependencies = getConstructorDependencies(classInfo);

        var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
        dependencyRelations.put(className, componentDependencyRelations);
        return componentDependencyRelations;
    }


    private ComponentMaker makeOrGetOtherComponent(String className) {
        var componentMaker = makeLionComponent(className);
        if (componentMaker != null) {
            return componentMaker;
        }
        return makeInterfaceComponent(className);
    }


    private List<ComponentMaker> getConstructorDependencies(ClassInfo classInfo) {

        var constructors = getConstructors(classInfo);

        if (constructors.isEmpty()) {
            return List.of();
        }

        var constructor = constructors.getFirst();

        return Arrays.stream(constructor.getParameterInfo())
                .map(p -> makeOrGetComponent(p.getTypeSignatureOrTypeDescriptor().toString()))
                .toList();
    }

    private static MethodInfoList getConstructors(ClassInfo classInfo) {
        var constructors = classInfo.getConstructorInfo();

        var autoWiredConstructors = constructors.filter(ctorInfo -> ctorInfo.hasAnnotation(Autowired.class));

        //als die meer dan 1 autowired heeft dan mogen er ook niet meer dan 1 normale constructors zijn
        if (autoWiredConstructors.size() > 1 && constructors.size() > 1) {
            throw new UnambiguousInjectionException("there are more than one constructor with @Autowired annotation or more than one constructors");
        }

        if (autoWiredConstructors.size() == 1 && constructors.size() > 1) {
            return autoWiredConstructors;
        }
        return constructors;
    }

    public ComponentMaker makeLionComponent(String className) {
        for (var c : configurations.values()) {

            var methods = c.getDeclaredMethodInfo().filter(f -> f.hasAnnotation(Lion.class));

            for (MethodInfo method : methods) {
                var mClassName = method.getTypeSignatureOrTypeDescriptor().getResultType().toString();
                if (!mClassName.equals(className)) {
                    continue;
                }

                var dependencies = Arrays.stream(method.getParameterInfo())
                        .map(p -> makeOrGetComponent(p.getTypeDescriptor().toString()))
                        .toList();

                var configuration = makeOrGetComponent(c.getName());

                return new LionComponentDependencyRelations(method, dependencies, configuration);
            }
        }
        return null;
    }
    private ComponentMaker makeInterfaceComponent(String name) {
        var interfaceClassInfo = results.getClassInfo(name);
        var classes=results.getClassesImplementing(name);

        if (classes.isEmpty()) {
            throw new NotExistsException("there is no class that implements with name " + name);
        }

        var autowired=classes.filter(c -> c.hasAnnotation(Autowired.class));
        if (autowired.isEmpty() && classes.size() > 1) {
            throw new UnambiguousInjectionException("there are to manny class that implements with name " + name);
        }

        ClassInfo interfaceImplementedClass = null;
        if (classes.size() > 1) {
            interfaceImplementedClass = autowired.getFirst();
        } else {
            interfaceImplementedClass = classes.getFirst();
        }
        //die gaat die zowizo vinden
        var component=makeOrGetComponent(interfaceImplementedClass.getName());
        var dependencies= new InterfaceComponentDependencyRelations(component, interfaceClassInfo);
        dependencyRelations.put(name, dependencies);
        return dependencies;
    }


}
