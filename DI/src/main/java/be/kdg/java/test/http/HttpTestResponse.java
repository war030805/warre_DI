package be.kdg.java.test.http;

import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.listeners.http.response.HttpStatus;
import org.junit.jupiter.api.Assertions;

import java.net.http.HttpResponse;

public record HttpTestResponse(int statusCode, String bodyStr, MediaType contentType) {
    public static HttpTestResponse map(HttpResponse<String> responseJava, MediaType contentType) {
        return new HttpTestResponse(responseJava.statusCode(), responseJava.body(), contentType);
    }

    public void isStatusCode(HttpStatus httpStatus) {
        Assertions.assertEquals(httpStatus.getValue(), statusCode);
    }

    public void bodyIsType(Class<?> clazz) {
        Assertions.assertDoesNotThrow(() -> body(clazz));
    }

    public Object body(Class<?> clazz) {
        return contentType.toObject(bodyStr, clazz);
    }
}
