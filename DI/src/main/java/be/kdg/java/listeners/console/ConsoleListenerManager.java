package be.kdg.java.listeners.console;

import be.kdg.java.annotations.ConsoleInputMapping;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.Listener;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;

import java.util.Arrays;
import java.util.stream.Stream;

public class ConsoleListenerManager {

    public static ConsoleListener makeConsoleListener(ComponentStorage controllers, DependencyStorage dependencyRelations) {
        var listeners= controllers.values()
                .stream()
                .flatMap(c -> getListeners(c, dependencyRelations))
                .toList();
        return new ConsoleListener(listeners);
    }

    private static Stream<Listener> getListeners(ClassInfo classInfo, DependencyStorage dependencyRelations) {
        return classInfo.getDeclaredMethodInfo()
                .stream()
                .filter(m -> m.hasAnnotation(ConsoleInputMapping.class))
                .map(m -> makeListener(classInfo, m, dependencyRelations));
    }

    private static Listener makeListener(ClassInfo classInfo, MethodInfo methodInfo, DependencyStorage dependencyRelations) {
        var annotation=methodInfo.loadClassAndGetMethod().getAnnotation(ConsoleInputMapping.class);
        var value= annotation.value();
        var name= classInfo.getName();
        var headClass= dependencyRelations.get(name);

        var dependencies = Arrays.stream(methodInfo.getParameterInfo())
                .map(p -> dependencyRelations.get(p.getTypeDescriptor().toString()))
                .toList();

        return new Listener(headClass, dependencies, methodInfo, value);
    }
}
