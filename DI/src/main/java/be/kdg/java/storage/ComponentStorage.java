package be.kdg.java.storage;

import io.github.classgraph.ClassInfo;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ComponentStorage extends ConcurrentHashMap<String, ClassInfo> {
    public void addAll(List<ClassInfo> classes) {
        classes.forEach(classInfo -> {
            this.put(classInfo.getName(), classInfo);
        });
    }

    public void addAll(ComponentStorage components) {
        this.putAll(components);
    }
}
