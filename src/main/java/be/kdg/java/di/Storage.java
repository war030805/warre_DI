package be.kdg.java.di;

import io.github.classgraph.ClassInfo;
import io.github.classgraph.ClassInfoList;

import java.util.HashMap;
import java.util.Map;

public class Storage {
    private Map<String, ClassInfo> components = new HashMap<>();


    public void addAll(ClassInfoList classInfoList) {
        classInfoList.forEach(classInfo -> {
            components.put(classInfo.getName(), classInfo);
        });
    }
}
