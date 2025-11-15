package be.kdg.java.exceptions;

public class StartupException extends AutoWarredException {
    public StartupException(String message) {
        super(message);
    }

    public StartupException(Throwable cause) {
        super(cause);
    }
}
