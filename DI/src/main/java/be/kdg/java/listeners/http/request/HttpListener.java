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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

public class HttpListener extends Thread {
    private static final AutoWarredLogger logger= AutoWarredLogger.getLogger(HttpListener.class);
    private final int port;
    private final Map<String, HttpHandeler> httpHandelers;


    public HttpListener(int port, List<HttpHandeler> httpHandelers) {
        this.port = port;
        this.httpHandelers = httpHandelers.stream()
                .collect(toMap(HttpHandeler::getFullPath, Function.identity()));
    }


    public void handle(DataOutputStream dos, HttpRequest httpRequest) {
        new Thread(() -> {
            var handeler= httpHandelers.get(httpRequest.method()+" "+httpRequest.url());
            HttpResponse response;
            if (handeler == null) {
                response= HttpResponse.notFound();
            } else {
                try {
                    response=handeler.activate(httpRequest);
                } catch (InvocationTargetException | IllegalAccessException e) {
                    logger.error(e);
                    response= HttpResponse.badRequest(e);
                }
            }
            try {
                dos.write(response.build()
                        .getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                logger.error(e);
                throw new HttpException(e);
            }
        }).start();
    }

    @Override
    public void run(){
        var isActive = true;

        try (var serverSocket = new ServerSocket(this.port)) {
            while (isActive) {
                try (var socket = serverSocket.accept()) {
                    var sb = new StringBuilder();

                    try (var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                        while (reader.ready()) {
                            sb.append(reader.readLine()).append('\n');
                        }

                        logger.info(sb.toString());

                        var request= HttpRequest.parse(sb.toString());

                        try (var dos = new DataOutputStream(socket.getOutputStream())) {
                            handle(dos, request);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new AutoWarredException(e);
        }
    }
}
