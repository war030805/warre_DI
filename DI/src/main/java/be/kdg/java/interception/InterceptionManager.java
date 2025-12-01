package be.kdg.java.interception;


import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.exceptions.AutoWarredException;

import java.lang.reflect.InvocationTargetException;

import static be.kdg.java.interception.CacheableManager.addCaching;
import static be.kdg.java.interception.LoggedManager.addLogging;

public abstract class InterceptionManager {
    public static Object addIntercept(Object intercept, Class<?>[] paramTypes, Object[] args, AutoWarredClassInfo classInfo) {
        try {
            intercept=addCaching(intercept,  paramTypes, args, classInfo);
            intercept=addLogging(intercept, paramTypes, args, classInfo);
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            throw new AutoWarredException(e);
        }
        return intercept;
    }
}
