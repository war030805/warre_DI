package be.kdg.java.classInfo;


import io.github.classgraph.MethodInfo;
import io.github.classgraph.MethodParameterInfo;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

public record AutoWarredParameterInfo(
        String returnType,
        List<AutoWarredAnnotationInfo> annotationInfoList,
        Class<?> returnTypeClass
) {

    public static AutoWarredParameterInfo create(MethodParameterInfo methodParameterInfo, Class<?> returnTypeClass) {
        return new AutoWarredParameterInfo(
                methodParameterInfo.getTypeSignatureOrTypeDescriptor().toString(),
                methodParameterInfo.getAnnotationInfo().stream()
                        .map(AutoWarredAnnotationInfo::create)
                        .toList(),
                returnTypeClass
        );
    }

    public boolean hasAnnotation(Class<?> aClass) {
        return annotationInfoList.stream().anyMatch(a -> a.clazz().equals(aClass));
    }

    public static List<AutoWarredParameterInfo> getParameterInfosFromMethod(MethodInfo methodInfo) {
        var parameterInfos = methodInfo.getParameterInfo();

        Class<?>[] parameterTypes;
        if (methodInfo.isConstructor()) {
            parameterTypes= methodInfo.loadClassAndGetConstructor().getParameterTypes();
        } else {
            parameterTypes= methodInfo.loadClassAndGetMethod().getParameterTypes();
        }


        var autoWarredParameterInfos = new LinkedList<AutoWarredParameterInfo>();
        for (int i = 0; i < parameterTypes.length; i++) {
            var parameterType = parameterTypes[i];
            var parameterInfo = parameterInfos[i];
            autoWarredParameterInfos.add(AutoWarredParameterInfo.create(parameterInfo, parameterType));
        }
        return autoWarredParameterInfos
                .stream()
                .toList();
    }

    public boolean isCollection() {
        return Collection.class.isAssignableFrom(returnTypeClass);
    }
}
