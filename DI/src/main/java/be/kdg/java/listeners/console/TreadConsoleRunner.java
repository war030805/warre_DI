package be.kdg.java.listeners.console;

public class TreadConsoleRunner extends Thread {
    private final ConsoleRunner consoleRunner;
    public TreadConsoleRunner(ConsoleRunner consoleRunner) {
        this.consoleRunner = consoleRunner;
        super(consoleRunner);
    }

    public ConsoleRunner getListener() {
        return consoleRunner;
    }

    @Override
    public void run() {
        consoleRunner.activate();
    }
}
