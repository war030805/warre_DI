package be.kdg.java.storage;

import be.kdg.java.annotations.Component;
import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Controller;
import be.kdg.java.dependecy.DependencyCreator;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.ListenerManager;
import be.kdg.java.scan.ComponentScanner;
import io.github.classgraph.ScanResult;

public class Storage {
    private final ComponentStorage components = new ComponentStorage();
    private final ComponentStorage configurations = new ComponentStorage();
    private final ComponentStorage controllers = new ComponentStorage();

    private final DependencyStorage dependencyRelations = new DependencyStorage();

    private final ScanResult results;

    private ListenerManager listeners;
    public Storage(ScanResult results) {
        this.results = results;
        addAll();
        makeAllDependencies();
        checkScanComponents();
        addAllListeners();
    }

    private void addAllListeners() {
        listeners=ListenerManager.getInstance();
        listeners.addListeners(controllers, dependencyRelations);
        listeners.start();
    }

    private void makeAllDependencies() {
        new DependencyCreator(components, configurations, dependencyRelations).makeAllDependencies();
    }

    private void checkScanComponents() {
        ComponentScanner.checkScanComponents(components)
                .forEach(storage -> {
                    components.addAll(storage.components);
                    configurations.addAll(storage.configurations);
                    dependencyRelations.putAll(storage.dependencyRelations);
                });
    }
    private void addAll() {
        components.addAll(results.getClassesWithAnnotation(Component.class).getStandardClasses());
        configurations.addAll(results.getClassesWithAnnotation(Configuration.class).getStandardClasses());
        controllers.addAll(results.getClassesWithAnnotation(Controller.class).getStandardClasses());
    }

    public Object makeObject(String className) {
        return dependencyRelations.get(className).makeObject();
    }

}
