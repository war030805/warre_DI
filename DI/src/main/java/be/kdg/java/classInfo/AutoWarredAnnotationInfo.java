package be.kdg.java.classInfo;

import be.kdg.java.logger.AutoWarredLogger;
import io.github.classgraph.AnnotationInfo;

import java.util.HashMap;

public record AutoWarredAnnotationInfo(String name, Class<?> clazz) {

    private static final HashMap<String, AutoWarredAnnotationInfo> autoWarredAnnotationInfoHashMap = new HashMap<>();
    private static final AutoWarredLogger logger= AutoWarredLogger.getLogger(AutoWarredAnnotationInfo.class);

    public static AutoWarredAnnotationInfo create(AnnotationInfo annotationInfo) {
        if (autoWarredAnnotationInfoHashMap.containsKey(annotationInfo.getName())) {
            return autoWarredAnnotationInfoHashMap.get(annotationInfo.getName());
        }
        Class<?> clazz= null;
        try {
            clazz = annotationInfo.getClassInfo().loadClass();
        } catch (IllegalArgumentException e) {
            logger.error(e);
        }
        var autoWarredAnnotationInfo = new AutoWarredAnnotationInfo(annotationInfo.getName(), clazz);
        autoWarredAnnotationInfoHashMap.put(annotationInfo.getName(), autoWarredAnnotationInfo);
        return autoWarredAnnotationInfo;
    }
}
