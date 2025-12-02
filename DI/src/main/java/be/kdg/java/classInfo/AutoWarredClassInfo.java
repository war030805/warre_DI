package be.kdg.java.classInfo;

import io.github.classgraph.ClassInfo;

import java.util.HashMap;
import java.util.List;

public record AutoWarredClassInfo(
        String name,
        List<AutoWarredAnnotationInfo> annotationInfoList,
        List<AutoWarredMethodInfo> methodInfos,
        Class<?> aClass,
        List<AutoWarredConstructorInfo> constructors
) {

    private static final HashMap<String, AutoWarredClassInfo> autoWarredClassInfoHashMap = new HashMap<>();

    public static AutoWarredClassInfo create(ClassInfo classInfo) {
        if (autoWarredClassInfoHashMap.containsKey(classInfo.getName())) {
            return autoWarredClassInfoHashMap.get(classInfo.getName());
        }
        var autoWarredClassInfo =new AutoWarredClassInfo(
                classInfo.getName(),
                classInfo.getAnnotationInfo().stream()
                        .map(AutoWarredAnnotationInfo::create)
                        .toList(),
                classInfo.getDeclaredMethodInfo().stream()
                        .map(AutoWarredMethodInfo::create)
                        .toList(),
                classInfo.loadClass(),
                classInfo.getConstructorInfo().stream()
                        .map(AutoWarredConstructorInfo::create)
                        .toList()
                );

        autoWarredClassInfoHashMap.put(classInfo.getName(), autoWarredClassInfo);
        return autoWarredClassInfo;
    }

    public boolean hasAnnotation(Class<?> aClass) {
        return annotationInfoList.stream()
                .anyMatch(autoWarredAnnotationInfo -> {
                    if (autoWarredAnnotationInfo.clazz()==null) return false;
                    return autoWarredAnnotationInfo.clazz().equals(aClass);
                });
    }

    public Class<?> loadClass() {
        return aClass;
    }

    public boolean aMethodHasAnnotation(Class<?> loggedClass) {
        return methodInfos.stream()
                .flatMap(m -> m.annotationInfoList().stream())
                .anyMatch(annotationInfo -> {
                    if (annotationInfo.clazz()==null) return false;
                    return annotationInfo.clazz().equals(loggedClass);
                });
    }
}
