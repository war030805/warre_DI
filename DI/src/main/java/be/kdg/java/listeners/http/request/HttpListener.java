package be.kdg.java.listeners.http.request;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.exceptions.HttpException;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.ServerSocket;
import java.net.Socket;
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


    public HttpListener(int port, List<HttpHandeler> httpHandelers) {
        this.port = port;
        this.httpHandelers = new ConcurrentHashMap<>(httpHandelers.stream()
                .collect(toMap(HttpHandeler::getFullPath, Function.identity())));
    }


    public void handle(DataOutputStream dos, HttpRequest httpRequest) {
        String fullPath=httpRequest.method().toString() + " " + httpRequest.url();
        var handeler = httpHandelers.get(fullPath);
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
            dos.write(response.build()
                    .getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            logger.error(e);
            throw new HttpException(e);
        }

    }

    @Override
    public void run() {
        try (var serverSocket = new ServerSocket(this.port)) {
            while (true) {
                var socket = serverSocket.accept(); // NIET in try-with-resources hier

                new Thread(() -> {
                    try (socket;
                         var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                         var dos = new DataOutputStream(socket.getOutputStream())) {

                        var sb = new StringBuilder();
                        String line;

                        int contentLength=0;

                        while ((line = reader.readLine()) != null && !line.isEmpty()) {
                            sb.append(line).append("\r\n");

                            contentLength += line.getBytes().length;

                            if (line.contains("Content-Length:")) {
                                line = line.substring(line.indexOf(":") + 2);

                                contentLength=Integer.parseInt(line);
                            }
                        }

//                        logger.info(sb.toString());

                        var request = HttpRequest.parse(sb.toString());
                        handle(dos, request); // handle wordt synchroon binnen deze thread

                    } catch (IOException e) {
                        logger.error(e);
                        throw new AutoWarredException(e);
                    }
                }).start();
            }
        } catch (IOException e) {
            throw new AutoWarredException(e);
        }
    }
}
