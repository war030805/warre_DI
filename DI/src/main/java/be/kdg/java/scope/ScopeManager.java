package be.kdg.java.scope;

import be.kdg.java.annotations.scope.Transient;
import be.kdg.java.annotations.scope.Singleton;

import static be.kdg.java.util.annotation.AnnotationUtil.hasClassAnnotation;

public class ScopeManager {
    private static SingletonStorage singletonStorage= new SingletonStorage();

    public static synchronized void add(Object object, Class<?> clazz) {
        if (hasClassAnnotation(clazz, Singleton.class)) {
            singletonStorage.put(clazz, object);
        } else if (hasClassAnnotation(clazz, Transient.class)) {
            RequestStorage.add(object, clazz);
        }
    }

    public static synchronized Object get(Class<?> clazz) {
        if (hasClassAnnotation(clazz, Singleton.class)) {
            return singletonStorage.get(clazz);
        }  else if (hasClassAnnotation(clazz, Transient.class)) {
            return RequestStorage.get(clazz);
        }
        return null;
    }

    public static synchronized void destroy(Scopes scopes, Class<?> clazz) {
        switch (scopes) {
            case REQUEST: RequestStorage.remove(); break;
            default: throw new IllegalArgumentException("Unsupported destroy of scope " + scopes);
        }
    }
}
