package be.kdg.java.di;

import be.kdg.java.di.annotations.Configuration;
import be.kdg.java.di.dependecy.ComponentMaker;
import be.kdg.java.di.dependecy.DependencyCreator;
import be.kdg.java.di.exceptions.AutoWarredException;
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
    }

    private void makeAllDependencies() {
        new DependencyCreator(components, configurations, dependencyRelations).makeAllDependencies();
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
