package be.kdg.java.listeners.http.request.data;

import be.kdg.java.listeners.http.MediaType;

public record HttpRequest(RequestMethod method, String url, MediaType contentType, String body, MediaType Accept) {

    public static HttpRequest parse(String rawRequest) {
        if (rawRequest == null || rawRequest.isBlank()) {
            throw new IllegalArgumentException("Empty HTTP request");
        }

        // Zoek scheiding tussen headers en body
        int sepIndex = rawRequest.indexOf("\r\n\r\n");
        int sepLen = 4;
        if (sepIndex < 0) {
            sepIndex = rawRequest.indexOf("\n\n");
            sepLen = 2;
        }

        String headerPart;
        String bodyPart;

        if (sepIndex >= 0) {
            headerPart = rawRequest.substring(0, sepIndex);
            bodyPart = rawRequest.substring(sepIndex + sepLen);
        } else {
            // Geen body gevonden
            headerPart = rawRequest;
            bodyPart = "";
        }

        String[] lines = headerPart.split("\\R");
        if (lines.length == 0) {
            throw new IllegalArgumentException("Invalid HTTP request: missing request line");
        }

        // Eerste lijn: "GET /path HTTP/1.1"
        String requestLine = lines[0].trim();
        String[] requestParts = requestLine.split("\\s+");
        if (requestParts.length < 2) {
            throw new IllegalArgumentException("Invalid request line: " + requestLine);
        }

        String method = requestParts[0];
        String url = requestParts[1];

        String contentType = null;
        String accept = null;

        // Headers parsen
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            int colonIndex = line.indexOf(':');
            if (colonIndex < 0) continue;

            String name = line.substring(0, colonIndex).trim();
            String value = line.substring(colonIndex + 1).trim();

            if (name.equalsIgnoreCase("Content-Type")) {
                contentType = value;
            } else if (name.equalsIgnoreCase("Accept")) {
                accept = value;
            }
        }

        return new HttpRequest(RequestMethod.valueOf(method), url, MediaType.parse(contentType), bodyPart, MediaType.parse(accept));
    }

    public static HttpRequest create(RequestMethod method, String url, MediaType contentType, Object body, MediaType accept) {
        String bodyString=null;
        if (body != null && contentType != null) {
            bodyString= contentType.fromObjectToSting(body);
        }
        return new HttpRequest(method, url, contentType, bodyString, accept);
    }

    public String[] getUrlParts() {
        return url.split("/");
    }


    public Object bodyToObject(Class<?> bodyParam) {
        return contentType.toObject(body, bodyParam);
    }
}
