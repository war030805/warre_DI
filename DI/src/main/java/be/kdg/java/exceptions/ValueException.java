package be.kdg.java.exceptions;

public class ValueException extends AutoWarredException {
    public ValueException(String message) {
        super(message);
    }

    public ValueException(Throwable cause) {
        super(cause);
    }
}
