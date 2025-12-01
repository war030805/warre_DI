package be.kdg.java.interception;


import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.interception.cach.CacheStorage;
import be.kdg.java.interception.cach.annotations.Cacheable;
import javassist.util.proxy.MethodHandler;
import javassist.util.proxy.ProxyFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

import static be.kdg.java.util.annotation.AnnotationUtil.hasMethodAnnotation;

public abstract class CacheableManager {
    private final static CacheStorage CACHE_STORAGE = new CacheStorage();

    protected static Object addCaching(Object intercept, Class<?>[] paramTypes, Object[] args, AutoWarredClassInfo classInfo)
            throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {

        if (!classInfo.aMethodHasAnnotation(Cacheable.class)) {
            return intercept;
        }

        ProxyFactory factory = new ProxyFactory();
        factory.setSuperclass(intercept.getClass());

        factory.setFilter(
                method -> hasMethodAnnotation(method,Cacheable.class)
        );

        MethodHandler handler = (self, method, proceed, arguments) -> {

            var name = getCacheName(method);
            var o = CACHE_STORAGE.get(name, method.getReturnType(), arguments);

            if (o != null) {
                return o;
            }

            o= proceed.invoke(self, arguments);
            CACHE_STORAGE.add(name, method.getReturnType(), arguments, o);

            return o;
        };


        return factory.create(paramTypes,args, handler);
    }


    private static String getCacheName(Method method) {
        var names = Arrays.stream(method.getDeclaredAnnotations())
                .filter(annotation -> annotation.annotationType() == Cacheable.class)
                .flatMap(annotation -> {
                    var c = (Cacheable) annotation;
                    return Arrays.stream(c.value());
                })
                .toList();

        if (names.isEmpty()) {
            return method.getName();
        }
        return String.join(".", names);
    }
}
