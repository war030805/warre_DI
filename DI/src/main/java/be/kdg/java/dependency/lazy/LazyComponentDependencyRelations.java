package be.kdg.java.dependency.lazy;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.exceptions.ObjectCreationException;
import javassist.util.proxy.MethodHandler;
import javassist.util.proxy.ProxyFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public record LazyComponentDependencyRelations(
        ComponentMaker parent
) implements ComponentMaker {
    @Override
    public Object makeObject() {
        ProxyFactory factory = new ProxyFactory();
        factory.setSuperclass(loadClass());

        MethodHandler handler = new MethodHandler() {
            private volatile Object target;

            private Object getTarget() {
                if (target == null) {
                    synchronized (this) {
                        if (target == null) {
                            target = parent.makeObject();
                        }
                    }
                }
                return target;
            }

            @Override
            public Object invoke(Object self, Method thisMethod, Method proceed, Object[] args) throws Throwable {
                Object realTarget = getTarget();
                return thisMethod.invoke(realTarget, args);
            }
        };

        // We gaan ervan uit dat type een no-arg constructor heeft
        try {
            return factory.create(new Class<?>[0], new Object[0], handler);
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            throw new ObjectCreationException(e);
        }
    }

    @Override
    public String getName() {
        return parent.getName();
    }

    @Override
    public Class<?> loadClass() {
        return parent.loadClass();
    }

    @Override
    public AutoWarredClassInfo getClassInfo() {
        return parent.getClassInfo();
    }
}
