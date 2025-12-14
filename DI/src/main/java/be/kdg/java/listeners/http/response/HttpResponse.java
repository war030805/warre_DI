package be.kdg.java.listeners.http.response;

import be.kdg.java.listeners.http.ContentTypeStorage;
import be.kdg.java.listeners.http.MediaType;

import java.nio.charset.StandardCharsets;

public record HttpResponse(HttpStatus statusCode, Object body, MediaType contentType) {
    public static HttpResponse notFound() {
        return new HttpResponse(HttpStatus.NOT_FOUND, null, ContentTypeStorage.get());
    }

    public static HttpResponse ok(Object body) {
        return new HttpResponse(HttpStatus.OK, body, ContentTypeStorage.get());
    }

    public static HttpResponse badRequest(Throwable throwable) {
        var o=ContentTypeStorage.get().makeFromThrowable(throwable);
        return new HttpResponse(HttpStatus.BAD_REQUEST, o, ContentTypeStorage.get());
    }



    public String build() {
        String bodyString;
        if (body == null) {
            bodyString = "";
        } else {
            bodyString= contentType.fromObjectToSting(body);
        }

        byte[] bodyBytes = bodyString.getBytes(StandardCharsets.UTF_8);

        String reasonPhrase = statusCode.name().replace('_', ' '); // bv. OK, NOT FOUND


        return "HTTP/1.1 " +
                statusCode.getValue() +
                " " +
                reasonPhrase +

                "\r\n" +

                "Content-Type: " + contentType.getText() + "\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "\r\n" +

                // 7. Body
                bodyString;
    }
}