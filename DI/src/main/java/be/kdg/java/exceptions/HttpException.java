package be.kdg.java.exceptions;

public class HttpException extends AutoWarredException {
    public HttpException(String message) {
        super(message);
    }

    public HttpException(Throwable cause) {
        super(cause);
    }
}
