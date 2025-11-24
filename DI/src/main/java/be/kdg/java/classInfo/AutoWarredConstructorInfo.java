package be.kdg.java.classInfo;

import io.github.classgraph.MethodInfo;

import java.util.Arrays;
import java.util.List;

public record AutoWarredConstructorInfo(
        List<AutoWarredAnnotationInfo> annotationInfoList,
        List<AutoWarredParameterInfo> parameterInfosList
) {
    public static AutoWarredConstructorInfo create(MethodInfo methodInfo) {
        return new AutoWarredConstructorInfo(
                methodInfo.getAnnotationInfo().stream().map(AutoWarredAnnotationInfo::create).toList(),
                Arrays.stream(methodInfo.getParameterInfo()).map(AutoWarredParameterInfo::create).toList()
        );
    }

    public boolean hasAnnotation(Class<?> clazz) {
        return annotationInfoList.stream()
                .anyMatch(autoWarredAnnotationInfo ->
                        autoWarredAnnotationInfo.clazz().equals(clazz));
    }

    public List<AutoWarredParameterInfo> getParameterInfo() {
        return parameterInfosList;
    }
}
