package be.kdg.java.dependecy;

import be.kdg.java.annotations.Autowired;
import be.kdg.java.annotations.Lion;
import be.kdg.java.exceptions.CycleException;
import be.kdg.java.exceptions.NotExistsException;
import be.kdg.java.exceptions.UnambiguousInjectionException;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.MethodInfoList;
import io.github.classgraph.ScanResult;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public record DependencyCreator(
        ComponentStorage components,
        ComponentStorage configurations,
        DependencyStorage dependencyRelations,
        ScanResult results
) {
    private static final Logger logger = Logger.getLogger(DependencyCreator.class.getName());

    public void makeAllDependencies() {
        components.keySet().forEach(className -> {
            try {
                makeOrGetDependencies(className);
            } catch (StackOverflowError e) {
                logger.log(Level.SEVERE, "Stack overflow", e);
                throw new CycleException("er is een cycle voor " + className, e);
            }
        });

    }

    private ComponentMaker makeOrGetDependencies(String className) {
        if (dependencyRelations.containsKey(className)) {
            return dependencyRelations.get(className);
        }

        var classInfo = components.get(className);

        //het kan zijn dat het dan een lion is
        if (classInfo == null) {
            var componentMaker = makeLionComponent(className);
            if (componentMaker != null) {
                return componentMaker;
            }
            return makeInterfaceComponent(className);

        }
        var dependencies = getConstructorDependencies(classInfo);

        var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
        dependencyRelations.put(className, componentDependencyRelations);
        return componentDependencyRelations;
    }


    private ComponentMaker makeLionComponent(String className) {
        for (var c : configurations.values()) {

            var methods = c.getDeclaredMethodInfo().filter(f -> f.hasAnnotation(Lion.class));

            for (MethodInfo method : methods) {
                var mClassName = method.getTypeSignatureOrTypeDescriptor().getResultType().toString();
                if (!mClassName.equals(className)) {
                    continue;
                }

                var dependencies = Arrays.stream(method.getParameterInfo())
                        .map(p -> makeOrGetDependencies(p.getTypeDescriptor().toString()))
                        .toList();

                var configuration = makeOrGetDependencies(c.getName());

                var lc = new LionComponentDependencyRelations(method, dependencies, configuration);
                dependencyRelations.put(className, lc);
                return lc;
            }
        }
        return null;
    }

    private List<ComponentMaker> getConstructorDependencies(ClassInfo classInfo) {

        var constructors = getConstructors(classInfo);

        if (constructors.isEmpty()) {
            return List.of();
        }

        var constructor = constructors.getFirst();

        return Arrays.stream(constructor.getParameterInfo())
                .map(p -> makeOrGetDependencies(p.getTypeSignatureOrTypeDescriptor().toString()))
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

    private ComponentMaker makeInterfaceComponent(String name) {
        var classes=results.getClassesImplementing(name);

        if (classes.isEmpty()) {
            throw new NotExistsException("there is no class that implements with name " + name);
        }

        var autowired=classes.filter(c -> c.hasAnnotation(Autowired.class));
        if (autowired.isEmpty() && classes.size() > 1) {
            throw new UnambiguousInjectionException("there are to manny class that implements with name " + name);
        }

        ClassInfo interfaceClass = null;
        if (classes.size() > 1) {
            interfaceClass = autowired.getFirst();
        } else {
            interfaceClass = classes.getFirst();
        }
        //die gaat die zowizo vinden
        var dependencies= makeOrGetDependencies(interfaceClass.getName());
        dependencyRelations.put(name, dependencies);
        return dependencies;
    }
}
