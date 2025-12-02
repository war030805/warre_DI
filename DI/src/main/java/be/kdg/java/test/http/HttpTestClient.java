package be.kdg.java.test.http;


import be.kdg.java.dependecy.annotations.Configuration;
import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.value.annotations.Value;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

@Configuration
public class HttpTestClient {
    private int port;

    @Value(value = "server.port", defaultValue = "8080")
    public void port(int port) {
        this.port = port;
    }

    public HttpResponse request(RequestMethod method, String url, MediaType contentType, Object body, MediaType accept) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            var javaRequestBuilder = java.net.http.HttpRequest.newBuilder()
                    .uri(URI.create(String.format("http://localhost:%d%s", port,url)));

            String bodyString= null;

            if (body != null && contentType != null) {
                bodyString= contentType.fromObjectToSting(body);
            }
            var bodyPublisher=java.net.http.HttpRequest.BodyPublishers.ofString(bodyString, StandardCharsets.UTF_8);

            if (contentType != null) {
                javaRequestBuilder.header("Content-Type", contentType.name());
            }

            if (accept != null) {
                javaRequestBuilder.header("Accept", accept.name());
            }
            switch (method) {
                case GET -> javaRequestBuilder = javaRequestBuilder.GET();
                case POST -> javaRequestBuilder = javaRequestBuilder.POST(bodyPublisher);
                case PUT -> javaRequestBuilder = javaRequestBuilder.PUT(bodyPublisher);
                case DELETE -> javaRequestBuilder = javaRequestBuilder.DELETE();

                default -> throw new IllegalArgumentException("Unsupported method: " + request.method());
            }

            var responseJava= client.send(javaRequestBuilder.build(), java.net.http.HttpResponse.BodyHandlers.ofString());

            return HttpResponse.map(responseJava, contentType, body.getClass());
        }
    }
}
