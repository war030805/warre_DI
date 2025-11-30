package be.kdg.java.value.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class ValueException extends AutoWarredException {
    public ValueException(String message) {
        super(message);
    }

    public ValueException(Throwable cause) {
        super(cause);
    }
}
