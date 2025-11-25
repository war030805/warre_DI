package be.kdg.java.listeners.http.response;

import be.kdg.java.listeners.http.ContentTypeStorage;
import be.kdg.java.parsing.json.GsonParser;

import java.nio.charset.StandardCharsets;

public record HttpResponse(HttpStatus statusCode, Object body, String contentType) {
    public static HttpResponse notFound() {
        // contentType null is gevaarlijk; beter defaulten naar iets
        return new HttpResponse(HttpStatus.NOT_FOUND, null, "text/plain");
    }

    public static HttpResponse ok(Object body) {
        return new HttpResponse(HttpStatus.OK, body, ContentTypeStorage.get());
    }

    public static HttpResponse badRequest(Throwable throwable) {
        return new HttpResponse(HttpStatus.BAD_REQUEST, throwable.getMessage(), "text/plain");
    }

    public String build() {
        // 1. Content-Type bepalen
        String ct = contentType != null ? contentType : "application/json";

        // 2. Body naar string
        String bodyString;
        if (body == null) {
            bodyString = "";
        } else if (ct.startsWith("application/json")) {
            bodyString = GsonParser.getJson(body);
        } else {
            bodyString = body.toString();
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
                "Content-Type: " + ct + "\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                // eventueel:
                // sb.append("Connection: close\r\n");

                // 6. Lege regel scheidt headers van body
                "\r\n" +

                // 7. Body
                bodyString;
    }
}