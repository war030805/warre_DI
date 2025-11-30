package be.kdg.java.scope;

import be.kdg.java.scope.annotations.Transient;
import be.kdg.java.scope.annotations.Singleton;

import static be.kdg.java.util.annotation.AnnotationUtil.hasClassAnnotation;

public abstract class ScopeManager {
    private static final SingletonStorage singletonStorage= new SingletonStorage();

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

    public static synchronized void destroy(Scopes scopes) {
        switch (scopes) {
            case REQUEST: RequestStorage.remove(); break;
            default: throw new IllegalArgumentException("Unsupported destroy of scope " + scopes);
        }
    }
}
