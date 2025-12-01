package be.kdg.java.classInfo;

import io.github.classgraph.AnnotationInfo;

import java.util.HashMap;

public record AutoWarredAnnotationInfo(String name, Class<?> clazz) {

    private static final HashMap<String, AutoWarredAnnotationInfo> autoWarredAnnotationInfoHashMap = new HashMap<>();

    public static AutoWarredAnnotationInfo create(AnnotationInfo annotationInfo) {
        if (autoWarredAnnotationInfoHashMap.containsKey(annotationInfo.getName())) {
            return autoWarredAnnotationInfoHashMap.get(annotationInfo.getName());
        }
        var autoWarredAnnotationInfo = new AutoWarredAnnotationInfo(annotationInfo.getName(),
                annotationInfo.getClassInfo().loadClass());
        autoWarredAnnotationInfoHashMap.put(annotationInfo.getName(), autoWarredAnnotationInfo);
        return autoWarredAnnotationInfo;
    }
}
