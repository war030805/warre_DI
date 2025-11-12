package be.kdg.java.di.exceptions;

public class NotExistsException extends AutoWarredException {

    public NotExistsException(Throwable cause, String name) {
        super(String.format("class %s is not a component", name), cause);
    }

    public NotExistsException(String name) {
        super(String.format("class %s is not a component", name));
    }
}
