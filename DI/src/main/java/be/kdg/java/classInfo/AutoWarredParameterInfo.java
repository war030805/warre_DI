package be.kdg.java.classInfo;


import io.github.classgraph.MethodParameterInfo;

import java.util.List;

public record AutoWarredParameterInfo(
        String returnType,
        List<AutoWarredAnnotationInfo> annotationInfoList
) {

    public static AutoWarredParameterInfo create(MethodParameterInfo methodParameterInfo) {
        return new AutoWarredParameterInfo(
                methodParameterInfo.getTypeSignatureOrTypeDescriptor().toString(),
                methodParameterInfo.getAnnotationInfo().stream()
                        .map(AutoWarredAnnotationInfo::create)
                        .toList()
        );
    }

    public String getReturn() {
        return returnType;
    }

    public boolean hasAnnotation(Class<?> aClass) {
        return annotationInfoList.stream().anyMatch(a -> a.clazz().equals(aClass));
    }
}
