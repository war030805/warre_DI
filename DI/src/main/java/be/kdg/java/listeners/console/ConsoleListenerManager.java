package be.kdg.java.listeners.console;

import be.kdg.java.dependency.list.ListComponentDependencyRelations;
import be.kdg.java.listeners.console.annotations.ConsoleInputMapping;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.listeners.console.annotations.ConsoleController;
import be.kdg.java.storage.ComponentStorage;

import java.util.stream.Stream;

public abstract class ConsoleListenerManager {

    public static ConsoleListener makeConsoleListener(ComponentStorage controllers, DependencyStorage dependencyRelations) {
        var listeners= controllers.getAllValues()
                .stream()
                .filter(c -> c.hasAnnotation(ConsoleController.class))
                .flatMap(c -> getListeners(c, dependencyRelations))
                .toList();
        return new ConsoleListener(listeners);
    }

    private static Stream<ConsoleRunner> getListeners(AutoWarredClassInfo classInfo, DependencyStorage dependencyRelations) {
        return classInfo.methodInfos()
                .stream()
                .filter(m -> m.hasAnnotation(ConsoleInputMapping.class))
                .map(m -> makeListener(classInfo, m, dependencyRelations));
    }

    private static ConsoleRunner makeListener(AutoWarredClassInfo classInfo, AutoWarredMethodInfo methodInfo, DependencyStorage dependencyRelations) {
        var annotation=methodInfo.method().getAnnotation(ConsoleInputMapping.class);
        var value= annotation.value();
        var name= classInfo.name();
        var headClass= dependencyRelations.getOne(name);

        var dependencies = methodInfo.parameterInfos().stream()
                .map(p -> {
                    if (p.isCollection()) {
                        return new ListComponentDependencyRelations(dependencyRelations.get(p.genericType())
                                .stream()
                                .toList(),
                                p.returnTypeClass()
                        );
                    }
                    return dependencyRelations.getOne(p.returnType());
                })
                .toList();

        return new ConsoleRunner(headClass, dependencies, methodInfo, value);
    }
}
