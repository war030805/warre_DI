package be.kdg.java.storage;

import io.github.classgraph.ClassInfo;

import java.util.HashMap;
import java.util.List;

public class ComponentStorage extends HashMap<String, ClassInfo> {
    public void addAll(List<ClassInfo> classes) {
        classes.forEach(classInfo -> {
            this.put(classInfo.getName(), classInfo);
        });
    }

    public void addAll(ComponentStorage components) {
        this.putAll(components);
    }
}
