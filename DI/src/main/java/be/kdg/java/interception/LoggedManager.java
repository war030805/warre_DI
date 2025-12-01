package be.kdg.java.interception;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.interception.logged.annotations.Logged;
import be.kdg.java.logger.AutoWarredLogger;
import javassist.util.proxy.MethodHandler;
import javassist.util.proxy.ProxyFactory;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import static be.kdg.java.util.annotation.AnnotationUtil.hasMethodAnnotation;

public abstract class LoggedManager {
    private final static AutoWarredLogger logger= AutoWarredLogger.getLogger(LoggedManager.class);
    public static Object addLogging(Object intercept, Class<?>[] paramTypes, Object[] args, AutoWarredClassInfo classInfo) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        if (!classInfo.aMethodHasAnnotation(Logged.class)) {
            return intercept;
        }

        ProxyFactory factory = new ProxyFactory();
        factory.setSuperclass(intercept.getClass());

        factory.setFilter(
                method -> hasMethodAnnotation(method, Logged.class)
        );

        MethodHandler handler = (self, method, proceed, arguments) -> {
            var startLog=String.format("enter method: %s from object %s with arguments %s",
                    method.getName(),
                    self.getClass().getName(),
                    Arrays.toString(arguments));

            logger.info("enter "+ startLog);
            var o= proceed.invoke(self, arguments);
            logger.info("exit  " + startLog);
            return o;
        };


        return factory.create(paramTypes,args, handler);
    }
}
