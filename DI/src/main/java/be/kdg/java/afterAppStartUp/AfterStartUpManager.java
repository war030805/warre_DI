package be.kdg.java.afterAppStartUp;

import be.kdg.java.afterAppStartUp.annotations.AfterAppStartUp;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.listeners.ListenerManager;

import java.util.LinkedList;
import java.util.List;

public class AfterStartUpManager {

    private record AfterStartupStorage(AutoWarredMethodInfo methodInfo, ComponentMaker componentMaker) {

        private Runnable getRunner() {
            return () -> {
                var headObject = componentMaker.makeObject();
                methodInfo.invoke(headObject);
            };
        }
    }

    private static final List<AfterStartupStorage> storage = new LinkedList<>();

    public static void createAfterStartup(DependencyStorage dependencyRelations) {
        dependencyRelations.getAllValues().forEach(c -> {
            addListeners(c.getClassInfo(), dependencyRelations);
        });
    }

    private static void addListeners(AutoWarredClassInfo classInfo, DependencyStorage dependencyRelations) {
        classInfo.methodInfos()
                .stream()
                .filter(m -> m.hasAnnotation(AfterAppStartUp.class))
                .forEach(m -> addListener(m, classInfo, dependencyRelations));
    }

    private static void addListener(AutoWarredMethodInfo methodInfo, AutoWarredClassInfo classInfo,
                                   DependencyStorage dependencyRelations) {
        storage.add(new AfterStartupStorage(methodInfo, dependencyRelations.getOne(classInfo.name())));
    }

    public static void run() {
        storage.forEach(s -> ListenerManager.getInstance().submit(s.getRunner()));
    }
}
