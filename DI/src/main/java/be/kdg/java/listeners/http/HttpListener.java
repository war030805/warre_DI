package be.kdg.java.listeners.http;

import be.kdg.java.exceptions.AutoWarredException;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;

public class HttpListener extends Thread {
    private final int port;


    public HttpListener(int port) {
        this.port = port;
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

                        try (var dos = new DataOutputStream(socket.getOutputStream())) {
//                            dos.write(this.handler.handleMessage(sb.toString())
//                                    .responseText()
//                                    .getBytes(StandardCharsets.UTF_8));
                        }

                        // TODO: deze code hoort thuis is een message handler
                    }
                }
            }
        } catch (IOException e) {
            throw new AutoWarredException(e);
        }
    }
}
