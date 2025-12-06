package be.kdg.java.dependency.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class UnambiguousInjectionException extends AutoWarredException {
    public UnambiguousInjectionException(String message) {
        super(message);
    }
}
