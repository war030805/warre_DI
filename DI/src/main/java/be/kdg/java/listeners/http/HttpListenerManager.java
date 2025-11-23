package be.kdg.java.listeners.http;

import be.kdg.java.annotations.controller.ConsoleController;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.console.ConsoleListener;
import be.kdg.java.storage.ComponentStorage;

public class HttpListenerManager {
    public static HttpListener makeConsoleListener(ComponentStorage controllers) {
        var listeners= controllers.values()
                .stream()
                .filter(c -> c.hasAnnotation(RestController.class))
                .map(c -> getListener(c, dependencyRelations))
                .toList();
        return new ConsoleListener(listeners);
    }

    private static getHttpResponseMakers()
}
