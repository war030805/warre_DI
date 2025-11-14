package be.kdg.java;

import be.kdg.java.annotations.Configuration;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.dependecy.DependencyCreator;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.scan.ComponentScanner;
import io.github.classgraph.ClassInfoList;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class Storage {
    private final ComponentStorage components = new ComponentStorage();
    private final ComponentStorage configurations = new ComponentStorage();

    private final Map<String, ComponentMaker> dependencyRelations = new HashMap<>();

    public Storage(ClassInfoList classInfoList) {
        addAll(classInfoList);
        makeAllDependencies();
        checkScanComponents();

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
    private void addAll(ClassInfoList classInfoList) {
        components.addAll(classInfoList);
        configurations.addAll(classInfoList.filter(f -> f.hasAnnotation(Configuration.class)));
    }

    public Object makeObject(String className) {
        try {
            return dependencyRelations.get(className).makeObject();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException |
                 InvocationTargetException e) {
            throw new AutoWarredException(e);
        }
    }

}
