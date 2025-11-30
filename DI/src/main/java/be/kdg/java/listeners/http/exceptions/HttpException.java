package be.kdg.java.listeners.http.exceptions;

import be.kdg.java.exceptions.AutoWarredException;

public class HttpException extends AutoWarredException {
    public HttpException(String message) {
        super(message);
    }

    public HttpException(Throwable cause) {
        super(cause);
    }
}
