package be.kdg.java.exceptions;

import be.kdg.java.di.exceptions.AutoWarredException;

public class CycleException extends AutoWarredException {
    public CycleException(String message) {
        super(message);
    }

    public CycleException(String message, Throwable cause) {
        super(message, cause);
    }

    public CycleException() {
    }

    public CycleException(Throwable cause) {
        super(cause);
    }
}
