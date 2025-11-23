package be.kdg.java.listeners.http.response;

import be.kdg.java.listeners.http.ContentTypeStorage;
import be.kdg.java.parsing.json.GsonParser;

// Status code? Headers?
public record HttpResponse(HttpStatus statusCode, Object body, String contentType) {
    public static HttpResponse notFound() {
        return new HttpResponse(HttpStatus.NOT_FOUND, null, null);
    }

    public static HttpResponse ok(Object body) {
        return new HttpResponse(HttpStatus.OK, body, ContentTypeStorage.get());
    }

    public static HttpResponse badRequest(Throwable throwable) {
        return new HttpResponse(HttpStatus.BAD_REQUEST, throwable.getMessage(), "text/plain");
    }


    public String build() {
        return "HTTP/1.1" + statusCode.getValue() + "\n" +
                "Content-Type: " + contentType + "\n" +
                "\n" +
                GsonParser.getJson(body);
    }
}
