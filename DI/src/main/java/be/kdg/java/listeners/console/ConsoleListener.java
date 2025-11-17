package be.kdg.java.listeners.console;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.exceptions.NotExistsException;
import be.kdg.java.listeners.Listener;
import be.kdg.java.logger.AutoWarredLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;

public class ConsoleListener implements Runnable {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(ConsoleListener.class);
    private final Map<String, List<Listener>> listeners;
    private volatile boolean running = true;

    public ConsoleListener(List<Listener> listeners) {
        this.listeners = listeners.stream()
                .collect(groupingBy(Listener::listenerStarter));
    }

    public void handle(String line) {
        new Thread(() -> {
            var listeners = this.listeners.get(line);
            if (listeners == null) {
                throw new NotExistsException("No listeners found for line: " + line);
            }
            listeners.forEach(Listener::activate);
        }).start();
    }


    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {

            while (running) {
                System.out.print("> ");
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                try {
                    handle(line);
                } catch (NotExistsException e) {
                    logger.error(e);
                }

            }
        } catch (IOException e) {
            logger.error(e);
        }
    }
}
