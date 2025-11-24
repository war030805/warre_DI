package be.kdg.java.classInfo;

import io.github.classgraph.AnnotationInfo;

public record AutoWarredAnnotationInfo(String name, Class<?> clazz) {

    public static AutoWarredAnnotationInfo create(AnnotationInfo annotationInfo) {
        return new AutoWarredAnnotationInfo(annotationInfo.getName(), annotationInfo.getClassInfo().loadClass());
    }
}
