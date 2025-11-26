package be.kdg.java.storage;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import io.github.classgraph.ClassInfo;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ComponentStorage extends ConcurrentHashMap<String, AutoWarredClassInfo> {
    public void addAll(List<ClassInfo> classes) {
        classes.forEach(classInfo -> {
            this.put(classInfo.getName(), AutoWarredClassInfo.create(classInfo));
        });
    }

    public void addAllAutoWarredClassInfo(List<AutoWarredClassInfo> classes) {
        classes.forEach(classInfo -> {
            this.put(classInfo.getName(), classInfo);
        });
    }

    public void addAll(ComponentStorage components) {
        this.putAll(components);
    }
}
