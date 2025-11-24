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

        var sb = new StringBuilder();

        // 4. Status line — LET OP SPATIE NA "HTTP/1.1"
        sb.append("HTTP/1.1 ")
                .append(statusCode.getValue())   // 200, 404, ...
                .append(" ")
                .append(reasonPhrase)            // OK, NOT FOUND, ...
                .append("\r\n");

        // 5. Headers
        sb.append("Content-Type: ").append(ct).append("\r\n");
        sb.append("Content-Length: ").append(bodyBytes.length).append("\r\n");
        // eventueel:
        // sb.append("Connection: close\r\n");

        // 6. Lege regel scheidt headers van body
        sb.append("\r\n");

        // 7. Body
        sb.append(bodyString);

        return sb.toString();
    }
}