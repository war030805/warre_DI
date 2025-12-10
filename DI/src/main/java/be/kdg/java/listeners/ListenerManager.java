package be.kdg.java.listeners;

import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.listeners.console.ConsoleListenerManager;
import be.kdg.java.listeners.http.request.HttpListenerManager;
import be.kdg.java.storage.ComponentStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListenerManager {

    private static ListenerManager instance;
    private final List<Runnable> listeners = new ArrayList<>();
    private final List<Thread> threads = new ArrayList<>();

    private final ExecutorService executor;

    private ListenerManager() {
        this.executor = Executors.newFixedThreadPool(10);
    }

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

    public void submit(Runnable runnable) {
        executor.submit(runnable);
    }
}
