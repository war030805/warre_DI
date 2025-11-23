package be.kdg.java.listeners.http.request;

import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.listeners.http.response.HttpResponse;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

public class HttpListener extends Thread {
    private final int port;
    private final Map<String, HttpHandeler> httpHandelers;


    public HttpListener(int port, List<HttpHandeler> httpHandelers) {
        this.port = port;
        this.httpHandelers = httpHandelers.stream()
                .collect(toMap(HttpHandeler::path, Function.identity()));
    }


    public void handle(DataOutputStream dos, HttpRequest httpRequest) {
        new Thread(() -> {
            var handeler= httpHandelers.get(httpRequest.url());

            if (handeler == null) {
                HttpResponse response= HttpResponse.notFound();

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

                        System.out.println(sb);


                        var request= HttpRequest.parse(sb.toString());

                        try (var dos = new DataOutputStream(socket.getOutputStream())) {
//                            dos.write(this.handler.handleMessage(sb.toString())
//                                    .responseText()
//                                    .getBytes(StandardCharsets.UTF_8));
                        }

                    }
                }
            }
        } catch (IOException e) {
            throw new AutoWarredException(e);
        }
    }
}
