package be.kdg.java.classInfo;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.logger.AutoWarredLogger;
import io.github.classgraph.MethodInfo;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

public record AutoWarredMethodInfo(
        List<AutoWarredAnnotationInfo> annotationInfoList,
        String returnTypeStr,
        List<AutoWarredParameterInfo> parameterInfos,
        Method method,
        String name,
        Class<?> returnType
) {

    private final static AutoWarredLogger logger= AutoWarredLogger.getLogger(AutoWarredMethodInfo.class);
    public boolean hasAnnotation(Class<?> clazz) {
        return annotationInfoList.stream().anyMatch(annotation -> {
            if (annotation.clazz()==null) return false;
            return annotation.clazz().equals(clazz);
        });
    }

    public static AutoWarredMethodInfo create(MethodInfo methodInfo) {
        return new AutoWarredMethodInfo(methodInfo.getAnnotationInfo()
                .stream()
                .map(AutoWarredAnnotationInfo::create)
                .toList(),
                methodInfo.getTypeSignatureOrTypeDescriptor().getResultType().toString(),
                Arrays.stream(methodInfo.getParameterInfo()).map(AutoWarredParameterInfo::create).toList(),
                methodInfo.loadClassAndGetMethod(),
                methodInfo.getName(),
                methodInfo.loadClassAndGetMethod().getReturnType()
        );
    }

    public Object invoke(Object object, Object... args) {
        try {
            return method.invoke(object, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            logger.error(e);
            throw new AutoWarredException(e);
        }
    }
}
