package be.kdg.java.dependecy;

import be.kdg.java.di.ComponentStorage;
import be.kdg.java.di.annotations.Autowired;
import be.kdg.java.di.annotations.Lion;
import be.kdg.java.di.dependecy.ComponentDependencyRelations;
import be.kdg.java.di.dependecy.ComponentMaker;
import be.kdg.java.di.dependecy.LionComponentDependencyRelations;
import be.kdg.java.di.exceptions.CycleException;
import be.kdg.java.di.exceptions.NotExistsException;
import be.kdg.java.di.exceptions.UnambiguousInjectionException;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;
import io.github.classgraph.MethodInfoList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DependencyCreator {
    private static Logger logger = LogManager.getLogger(DependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;

    private final Map<String, ComponentMaker> dependencyRelations;

    public DependencyCreator(ComponentStorage components, ComponentStorage configurations, Map<String, ComponentMaker> dependencyRelations) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
    }

    public void makeAllDependencies() {
        components.keySet().forEach(className -> {
            try {
                makeOrGetDependencies(className);
            } catch (StackOverflowError e) {
                logger.error("Stack overflow while trying to make dependencies for {}", e);
                throw new CycleException("er is een cycle voor "+ className, e);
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
            return makeLionComponent(className);
        }
        var dependencies = getConstructorDependencies(classInfo);

        var componentDependencyRelations = new ComponentDependencyRelations(dependencies, classInfo);
        dependencyRelations.put(className, componentDependencyRelations);
        return componentDependencyRelations;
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

        if (autoWiredConstructors.size()==1 && constructors.size()>1) {
            return autoWiredConstructors;
        }
        return constructors;
    }
}
