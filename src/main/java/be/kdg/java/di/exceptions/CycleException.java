package be.kdg.java.di.exceptions;

public class CycleException extends AutoWarredException {
    public CycleException(String message) {
        super(message);
    }
}
