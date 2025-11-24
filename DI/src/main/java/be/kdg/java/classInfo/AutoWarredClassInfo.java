package be.kdg.java.classInfo;

import io.github.classgraph.ClassInfo;

import java.util.List;

public record AutoWarredClassInfo(
        String name,
        List<AutoWarredAnnotationInfo> annotationInfoList,
        List<AutoWarredMethodInfo> methodInfos,
        Class<?> aClass,
        List<AutoWarredConstructorInfo> constructors
) {

    public static AutoWarredClassInfo create(ClassInfo classInfo) {
        return new AutoWarredClassInfo(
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
    }

    public boolean hasAnnotation(Class<?> aClass) {
        return annotationInfoList.stream()
                .anyMatch(autoWarredAnnotationInfo ->
                        autoWarredAnnotationInfo.clazz().equals(aClass));
    }

    public List<AutoWarredMethodInfo> getDeclaredMethodInfo() {
        return methodInfos;
    }

    public Class<?> loadClass() {
        return aClass;
    }

    public List<AutoWarredConstructorInfo> getConstructorInfo() {
        return constructors;
    }

    public String getName() {
        return name;
    }
}
