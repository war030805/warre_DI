package be.kdg.java.dependency.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class ObjectCreationException extends AutoWarredException {
    public ObjectCreationException(Throwable cause) {
        super(cause);
    }
}
