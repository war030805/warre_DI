package be.kdg.java.util.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

public abstract class AnnotationUtil {


    public static boolean hasMethodAnnotation(Method method, Class<? extends Annotation> target) {
        return hasAnnotation(method, target);
    }

    public static boolean hasClassAnnotation(Class<?> clazz, Class<? extends Annotation> target) {
        return hasAnnotation(clazz, target);
    }

    public static boolean hasAnnotation(AnnotatedElement element, Class<? extends Annotation> target) {
        return hasAnnotationRecursive(element, target, new HashSet<>());
    }

    private static boolean hasAnnotationRecursive(AnnotatedElement element,
                                                  Class<? extends Annotation> target,
                                                  Set<Class<?>> visited) {
        // 1. Direct aanwezig?
        if (element.isAnnotationPresent(target)) {
            return true;
        }

        // 2. Check meta-annotaties
        for (Annotation ann : element.getAnnotations()) {
            Class<?> type = ann.annotationType();

            if (!visited.add(type)) {
                continue; // infinite loop vermijden
            }

            // Zit target op de annotation zelf?
            if (type.isAnnotationPresent(target)) {
                return true;
            }

            // Nog dieper (meta-meta-annotaties)
            if (hasAnnotationRecursive(type, target, visited)) {
                return true;
            }
        }

        return false;
    }

}
