package be.kdg.java.di.interception;

import be.kdg.java.di.exceptions.AutoWarredException;

import java.lang.reflect.InvocationTargetException;

import static be.kdg.java.di.interception.CacheableManager.addCaching;

public abstract class InterceptionManager {
    public static Object addIntercept(Object intercept, Class<?>[] paramTypes, Object[] args) {
        try {
            intercept=addCaching(intercept,  paramTypes, args);
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            throw new AutoWarredException(e);
        }
        return intercept;
    }
}
