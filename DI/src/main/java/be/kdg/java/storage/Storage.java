package be.kdg.java.storage;

import be.kdg.java.annotations.Component;
import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.controller.Controller;
import be.kdg.java.dependecy.DependencyCreator;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.ListenerManager;
import be.kdg.java.scan.ComponentScanner;
import io.github.classgraph.ScanResult;

public class Storage {
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final ComponentStorage controllers;

    private final DependencyStorage dependencyRelations;


    public Storage(ScanResult results) {
        this();
        addAll(results);
        makeAllDependencies(results);
        checkScanComponents();
    }

    private Storage() {
        components = new ComponentStorage();
        configurations = new ComponentStorage();
        controllers = new ComponentStorage();
        dependencyRelations = new DependencyStorage();
    }

    public Storage(ComponentStorage components, ComponentStorage configurations, ComponentStorage controllers,
                   DependencyStorage dependencyRelations) {
        this.components=components;
        this.configurations=configurations;
        this.controllers=controllers;
        this.dependencyRelations=dependencyRelations;
    }

    private void makeAllDependencies(ScanResult results) {
        new DependencyCreator(components, configurations, dependencyRelations, results).makeAllDependencies();
    }

    private void checkScanComponents() {
        ComponentScanner.checkScanComponents(components)
                .forEach(storage -> {
                    components.addAll(storage.components);
                    configurations.addAll(storage.configurations);
                    dependencyRelations.putAll(storage.dependencyRelations);
                });
    }
    private void addAll(ScanResult results) {
        components.addAll(results.getClassesWithAnnotation(Component.class).getStandardClasses());
        configurations.addAll(results.getClassesWithAnnotation(Configuration.class).getStandardClasses());
        controllers.addAll(results.getClassesWithAnnotation(Controller.class).getStandardClasses());
    }

    public Object makeObject(String className) {
        return dependencyRelations.get(className).makeObject();
    }

    public void addAllListeners() {
        ListenerManager listeners = ListenerManager.getInstance();
        listeners.addListeners(controllers, dependencyRelations);
        listeners.start();
    }
}
