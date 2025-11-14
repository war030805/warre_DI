package be.kdg.java.listeners;

import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.console.ConsoleListenerManager;
import be.kdg.java.storage.ComponentStorage;

import java.util.ArrayList;
import java.util.List;

public class ListenerManager {

    private static ListenerManager instance;
    private final List<Thread> listeners = new ArrayList<>();

    private ListenerManager() {}

    public void addListeners(ComponentStorage controllers, DependencyStorage dependencyRelations) {
        listeners.add(new Thread(ConsoleListenerManager.makeConsoleListener(controllers, dependencyRelations)));
    }

    public void start() {
        listeners.forEach(Thread::start);
    }
    public void stop() {
        listeners.forEach(Thread::interrupt);
    }
    public static ListenerManager getInstance() {
        if (instance == null) {
            instance = new ListenerManager();
        }
        return instance;
    }
}
