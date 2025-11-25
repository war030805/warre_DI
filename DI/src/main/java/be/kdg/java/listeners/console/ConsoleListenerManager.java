package be.kdg.java.listeners.console;

import be.kdg.java.annotations.ConsoleInputMapping;
import be.kdg.java.annotations.controller.ConsoleController;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.storage.ComponentStorage;

import java.util.stream.Stream;

public abstract class ConsoleListenerManager {

    public static ConsoleListener makeConsoleListener(ComponentStorage controllers, DependencyStorage dependencyRelations) {
        var listeners= controllers.values()
                .stream()
                .filter(c -> c.hasAnnotation(ConsoleController.class))
                .flatMap(c -> getListeners(c, dependencyRelations))
                .toList();
        return new ConsoleListener(listeners);
    }

    private static Stream<ConsoleRunner> getListeners(AutoWarredClassInfo classInfo, DependencyStorage dependencyRelations) {
        return classInfo.getDeclaredMethodInfo()
                .stream()
                .filter(m -> m.hasAnnotation(ConsoleInputMapping.class))
                .map(m -> makeListener(classInfo, m, dependencyRelations));
    }

    private static ConsoleRunner makeListener(AutoWarredClassInfo classInfo, AutoWarredMethodInfo methodInfo, DependencyStorage dependencyRelations) {
        var annotation=methodInfo.loadClassAndGetMethod().getAnnotation(ConsoleInputMapping.class);
        var value= annotation.value();
        var name= classInfo.getName();
        var headClass= dependencyRelations.get(name);

        var dependencies = methodInfo.getParameterInfo().stream()
                .map(p -> dependencyRelations.get(p.getReturn()))
                .toList();

        return new ConsoleRunner(headClass, dependencies, methodInfo, value);
    }
}
