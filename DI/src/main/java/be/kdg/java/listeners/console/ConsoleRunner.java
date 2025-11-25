package be.kdg.java.listeners.console;

import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.scope.ScopeManager;
import be.kdg.java.scope.Scopes;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public record ConsoleRunner(ComponentMaker headClass, List<ComponentMaker> dependencies, AutoWarredMethodInfo methodInfo, String listenerStarter) implements Runnable {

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

    public TreadConsoleRunner makeThread() {
        var t= new TreadConsoleRunner(this);
        t.start();
        return t;
    }

    public void destroy(Scopes scopes) {
        ScopeManager.destroy(scopes);
    }
}
