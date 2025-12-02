package be.kdg.java.listeners.http.response;

import be.kdg.java.listeners.http.ContentTypeStorage;
import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.parsing.json.GsonParser;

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

    public static HttpResponse map(java.net.http.HttpResponse<String> responseJava, MediaType contentType, Class<?> clazz) {
        Object o=  contentType.toObject(responseJava.body(), clazz);

        return new HttpResponse(HttpStatus.fromValue(responseJava.statusCode()),, ContentTypeStorage.get());
    }

    public String build() {
        // 1. Content-Type bepalen


        // 2. Body naar string
        String bodyString;
        if (body == null) {
            bodyString = "";
        } else {
            bodyString= contentType.fromObjectToSting(body);
        }

        byte[] bodyBytes = bodyString.getBytes(StandardCharsets.UTF_8);

        // 3. Reason phrase (pas aan indien je HttpStatus.getReasonPhrase() hebt)
        String reasonPhrase = statusCode.name().replace('_', ' '); // bv. OK, NOT FOUND

        // 4. Status line — LET OP SPATIE NA "HTTP/1.1"

        return "HTTP/1.1 " +
                statusCode.getValue() +   // 200, 404, ...
                " " +
                reasonPhrase +            // OK, NOT FOUND, ...
                "\r\n" +

                // 5. Headers
                "Content-Type: " + contentType.getText() + "\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                // eventueel:
                // sb.append("Connection: close\r\n");

                // 6. Lege regel scheidt headers van body
                "\r\n" +

                // 7. Body
                bodyString;
    }
}