package be.kdg.java.storage;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import io.github.classgraph.ClassInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ComponentStorage extends ConcurrentHashMap<String, List<AutoWarredClassInfo>> {
    public void addAll(List<ClassInfo> classes) {
        classes.forEach(classInfo -> this.put(classInfo.getName(), AutoWarredClassInfo.create(classInfo)));
    }

    public void addAllAutoWarredClassInfo(List<AutoWarredClassInfo> classes) {
        classes.forEach(classInfo -> this.put(classInfo.name(), classInfo));
    }

    public void addAll(ComponentStorage components) {
        this.putAll(components);
    }

    public List<AutoWarredClassInfo> put(String key, AutoWarredClassInfo classInfo) {
        var list= this.get(key);
        if (list == null) {
            list= new ArrayList<>();
        }
        list.add(classInfo);
        this.put(key, list);
        return list;
    }

    public AutoWarredClassInfo getOne(String key) {
        var list= this.get(key);
        if (list == null || list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            throw new UnambiguousInjectionException("there are more than one instance of "+key);
        }
        return list.getFirst();
    }

    public List<AutoWarredClassInfo> getAllValues() {
        return super.values().stream()
                .flatMap(Collection::stream)
                .toList();
    }
}
