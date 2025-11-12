package be.kdg.java.di.exceptions;

public class AutoWarredException extends RuntimeException {
    public AutoWarredException() {
    }

    public AutoWarredException(String message) {
        super(message);
    }

    public AutoWarredException(Throwable cause) {
        super(cause);
    }

    public AutoWarredException(String message, Throwable cause) {
        super(message, cause);
    }

    public AutoWarredException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
