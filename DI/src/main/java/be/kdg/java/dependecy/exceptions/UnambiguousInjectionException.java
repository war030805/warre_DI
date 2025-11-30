package be.kdg.java.dependecy.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class UnambiguousInjectionException extends AutoWarredException {
    public UnambiguousInjectionException(String message) {
        super(message);
    }
}
