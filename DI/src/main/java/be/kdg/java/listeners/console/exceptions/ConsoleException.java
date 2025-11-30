package be.kdg.java.listeners.console.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class ConsoleException extends AutoWarredException {
    public ConsoleException(String message) {
        super(message);
    }
}
