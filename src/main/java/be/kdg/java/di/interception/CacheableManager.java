package be.kdg.java.di.interception;

import be.kdg.java.di.annotations.Cacheable;
import be.kdg.java.di.interception.cach.CacheStorage;
import javassist.util.proxy.MethodHandler;
import javassist.util.proxy.ProxyFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

public abstract class CacheableManager {
    public final static CacheStorage CACHE_STORAGE = new CacheStorage();

    protected static Object addCaching(Object intercept, Class<?>[] paramTypes, Object[] args)
            throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {

        ProxyFactory factory = new ProxyFactory();
        factory.setSuperclass(intercept.getClass());

        factory.setFilter(
                method -> Arrays.stream(method.getDeclaredAnnotations()).anyMatch(
                        annotation -> annotation.annotationType() == Cacheable.class)
        );

        MethodHandler handler = (_, method, _, arguments) -> {

            var name = getCacheName(method);
            var o = CACHE_STORAGE.get(name, method.getReturnType(), arguments);

            if (o != null) {
                return o;
            }

            o= method.invoke(intercept, arguments);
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
