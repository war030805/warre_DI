package be.kdg.java.listeners.http.response;

public record HttpResponseErrorMessage(
        String error,
        String message,
        String where
) {
    public static HttpResponseErrorMessage parse(Throwable t) {
        return new HttpResponseErrorMessage(t.getClass().getSimpleName(), t.getMessage(), t.getCause().getMessage());
    }
}
