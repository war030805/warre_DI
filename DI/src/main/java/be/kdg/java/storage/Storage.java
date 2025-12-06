package be.kdg.java.storage;

import be.kdg.java.afterAppStartUp.AfterStartUpManager;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.listeners.annotations.Controller;
import be.kdg.java.scope.annotations.Singleton;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.listeners.ListenerManager;
import be.kdg.java.scan.ComponentScanner;
import io.github.classgraph.ScanResult;

public class Storage {
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final ComponentStorage controllers;
    private final ComponentStorage singletons;

    private final DependencyStorage dependencyRelations;


    public Storage(ScanResult results) {
        this();
        addAll(results);
        checkScanComponents();
        makeAllDependencies(results);
        makeSingletons();
    }

    private Storage() {
        components = new ComponentStorage();
        configurations = new ComponentStorage();
        controllers = new ComponentStorage();
        singletons = new ComponentStorage();

        dependencyRelations = new DependencyStorage();
    }

    public Storage(ComponentStorage components, ComponentStorage configurations, ComponentStorage controllers,
                   DependencyStorage dependencyRelations) {
        this.components=components;
        this.configurations=configurations;
        this.controllers=controllers;
        this.dependencyRelations=dependencyRelations;

        singletons= new ComponentStorage();

        singletons.addAllAutoWarredClassInfo(
                components.getAllValues().stream()
                .filter(c -> c.hasAnnotation(Singleton.class))
                .toList());

    }

    private void makeAllDependencies(ScanResult results) {
        new DependencyCreator(components, configurations, dependencyRelations, results).makeAllDependencies();
    }

    private void checkScanComponents() {
        ComponentScanner.checkScanComponents(components)
                .forEach(storage -> {
                    components.addAll(storage.components);
                    configurations.addAll(storage.configurations);
                    controllers.addAll(storage.controllers);
                    singletons.addAll(storage.singletons);
                    dependencyRelations.putAll(storage.dependencyRelations);
                });
    }
    private void addAll(ScanResult results) {
        components.addAll(results.getClassesWithAnnotation(Component.class).getStandardClasses());
        configurations.addAll(results.getClassesWithAnnotation(Configuration.class).getStandardClasses());
        controllers.addAll(results.getClassesWithAnnotation(Controller.class).getStandardClasses());
        singletons.addAll(results.getClassesWithAnnotation(Singleton.class).getStandardClasses());
    }

    public Object makeObject(String className) {
        return dependencyRelations.getOne(className).makeObject();
    }

    public void addAllListeners() {
        AfterStartUpManager.createAfterStartup(dependencyRelations);
        ListenerManager listener = ListenerManager.getInstance();
        listener.addListeners(controllers, dependencyRelations);
        listener.start();
    }

    public void makeSingletons() {
        singletons.keySet().forEach(name -> {
            dependencyRelations.get(name)
                    .forEach(ComponentMaker::makeObject);
        });
    }
}
