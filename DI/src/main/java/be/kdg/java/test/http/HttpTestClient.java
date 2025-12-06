package be.kdg.java.test.http;


import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.value.annotations.Value;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;

@Configuration
public class HttpTestClient {
    private int port;

    public HttpTestClient() {
        System.out.println();
    }

    @Value(value = "server.port", defaultValue = "8080")
    public void port(int port) {
        this.port = port;
    }

    public HttpTestResponse request(RequestMethod method, String url, MediaType contentType, Object body, MediaType accept) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            var javaRequestBuilder = java.net.http.HttpRequest.newBuilder()
                    .uri(URI.create(String.format("http://localhost:%d%s", port,url)));


            java.net.http.HttpRequest.BodyPublisher bodyPublisher=null;
            if (body != null && contentType != null) {
                var bodyString= contentType.fromObjectToSting(body);
                bodyPublisher = java.net.http.HttpRequest.BodyPublishers.ofString(bodyString);
            }




            if (contentType != null) {
                javaRequestBuilder.header("Content-Type", contentType.getText());
            }

            if (accept != null) {
                javaRequestBuilder.header("Accept", accept.getText());
            }
            switch (method) {
                case GET -> javaRequestBuilder = javaRequestBuilder.GET();
                case POST -> javaRequestBuilder = javaRequestBuilder.POST(bodyPublisher);
                case PUT -> javaRequestBuilder = javaRequestBuilder.PUT(bodyPublisher);
                case DELETE -> javaRequestBuilder = javaRequestBuilder.DELETE();

                default -> throw new IllegalArgumentException("Unsupported method: " + method.name());
            }

            var responseJava= client.send(javaRequestBuilder.build(), java.net.http.HttpResponse.BodyHandlers.ofString());


            return HttpTestResponse.map(responseJava, accept);
        }
    }
}
