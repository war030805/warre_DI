package be.kdg.java.listeners;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import io.github.classgraph.MethodInfo;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public record Listener(ComponentMaker headClass, List<ComponentMaker> dependencies, MethodInfo methodInfo, String listenerStarter) implements Runnable {

    public Object activate() {
        var headObject= headClass.makeObject();
        Object[] args = new Object[dependencies.size()];

        for (int i = 0; i < args.length; i++) {
            args[i] = dependencies.get(i).makeObject();
        }

        try {
            return methodInfo.loadClassAndGetMethod().invoke(headObject, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new AutoWarredException(e);
        }
    }

    @Override
    public void run() {
        activate();
    }
}
