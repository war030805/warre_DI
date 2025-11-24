package be.kdg.java.listeners.http.request;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.listeners.http.HttpPathVariableStorage;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.handeler.HttpFullPathHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpPathVariableHandeler;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

public class HttpListener extends Thread {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(HttpListener.class);
    private final int port;
    private final Map<String, HttpHandeler> httpHandelers;
    private final HttpPathVariableStorage httpPathVariableStorage;


    public HttpListener(int port, List<HttpHandeler> httpHandelers) {
        this.port = port;
        this.httpHandelers = new ConcurrentHashMap<>(httpHandelers.stream()
                .filter(httpHandeler -> httpHandeler instanceof HttpFullPathHandeler)
                .map(HttpFullPathHandeler.class::cast)
                .collect(toMap(HttpFullPathHandeler::getFullPath, Function.identity())));


        httpPathVariableStorage = new HttpPathVariableStorage(
                httpHandelers.stream()
                        .filter(httpHandeler -> httpHandeler instanceof HttpPathVariableHandeler)
                        .map(HttpPathVariableHandeler.class::cast)
                        .toList()
        );
    }


    public void handle(DataOutputStream dos, HttpRequest httpRequest) {
        String fullPath = httpRequest.method().toString() + " " + httpRequest.url();
        var handeler = httpHandelers.get(fullPath);

        if (handeler == null) {
            handeler= httpPathVariableStorage.getHttpHandeler(httpRequest);
        }
        HttpResponse response;
        if (handeler == null) {
            response = HttpResponse.notFound();
        } else {
            try {
                response = handeler.activate(httpRequest);
            } catch (InvocationTargetException | IllegalAccessException e) {
                logger.error(e);
                response = HttpResponse.badRequest(e);
            }
        }
        try {
            var bytes = response.build().getBytes(StandardCharsets.UTF_8);
            dos.write(bytes);
            dos.flush();
        } catch (IOException e) {
            logger.error(e);
        }

    }

    @Override
    public void run() {
        try (var serverSocket = new ServerSocket(this.port)) {
            while (true) {
                var socket = serverSocket.accept();

                new Thread(() -> {
                    try (socket;
                         var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                         var dos = new DataOutputStream(socket.getOutputStream())) {

                        var headerSb = new StringBuilder();
                        String line;


                        while ((line = reader.readLine()) != null && !line.isEmpty()) {
                            headerSb.append(line).append("\r\n");

                        }

                        if (headerSb.isEmpty()) {
                            return;
                        }

                        // 2. Content-Length uit headers halen (optioneel)
                        int contentLength = extractContentLength(headerSb.toString());

                        // 3. Body lezen (als Content-Length > 0)
                        String body = "";
                        if (contentLength > 0) {
                            char[] buf = new char[contentLength];
                            int totalRead = 0;
                            while (totalRead < contentLength) {
                                int r = reader.read(buf, totalRead, contentLength - totalRead);
                                if (r == -1) break; // onverwacht einde
                                totalRead += r;
                            }
                            body = new String(buf, 0, totalRead);
                        }

                        // 4. Volledig raw request opbouwen (headers + lege lijn + body)
                        var rawRequest = headerSb.append("\r\n").append(body).toString();

                        // 5. Parson & afhandelen
                        var request = HttpRequest.parse(rawRequest);
                        handle(dos, request);

                    } catch (IOException e) {
                        logger.error(e);
                    }
                }).start();
            }
        } catch (IOException e) {
            logger.error(e);
            throw new AutoWarredException(e);
        }
    }

    private static int extractContentLength(String headers) {
        for (String headerLine : headers.split("\r\n")) {
            if (headerLine.toLowerCase().startsWith("content-length:")) {
                var value = headerLine.substring("content-length:".length()).trim();
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 0;
    }
}
