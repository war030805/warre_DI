package be.kdg.java.listeners;

import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.console.ConsoleListenerManager;
import be.kdg.java.listeners.http.request.HttpListenerManager;
import be.kdg.java.storage.ComponentStorage;

import java.util.ArrayList;
import java.util.List;

public class ListenerManager {

    private static ListenerManager instance;
    private final List<Runnable> listeners = new ArrayList<>();
    private final List<Thread> threads = new ArrayList<>();


    public void addListeners(ComponentStorage controllers, DependencyStorage dependencyRelations) {
        listeners.add(ConsoleListenerManager.makeConsoleListener(controllers, dependencyRelations));
        listeners.add(HttpListenerManager.makeHttpListener(controllers, dependencyRelations));
    }

    public void start() {
        listeners.forEach(l -> {
            var thread = new Thread(l);
            threads.add(thread);
            thread.start();
        });
    }

    public void stop() {
        threads.forEach(Thread::interrupt);
        listeners.clear();
        threads.clear();
    }
    public static ListenerManager getInstance() {
        if (instance == null) {
            instance = new ListenerManager();
        }
        return instance;
    }
}
