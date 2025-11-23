package be.kdg.java.listeners.http.response;

// Status code? Headers?
public record HttpResponse(HttpStatus statusCode, Object body, String contentType) {
    public static HttpResponse notFound() {
        return new HttpResponse(HttpStatus.NOT_FOUND, null, null);
    }

    public static HttpResponse ok(String body, String contentType) {
        return new HttpResponse(HttpStatus.OK, body,contentType);
    }


    public String build() {
        StringBuilder result = new StringBuilder();

        result.append("HTTP/1.1").append(statusCode.getValue()).append("\n");

        result.append("Content-Type: ").append(contentType).append("\n");
    }
}
