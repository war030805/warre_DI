package be.kdg.java.listeners.http;

import be.kdg.java.exceptions.HttpException;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.handeler.HttpHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpPathVariableHandeler;

import java.util.List;

public class HttpPathVariableStorage {
    private final List<HttpPathVariableHandeler> httpPathVariableHandelers;

    public HttpPathVariableStorage(List<HttpPathVariableHandeler> httpPathVariableHandelers) {
        this.httpPathVariableHandelers = httpPathVariableHandelers;
    }


    public HttpHandeler getHttpHandeler(HttpRequest httpRequest) {

        for (HttpPathVariableHandeler httpPathVariableHandeler : httpPathVariableHandelers) {
            if (httpPathVariableHandeler.fits(httpRequest)) {
                return httpPathVariableHandeler;
            }
        }

        return null;
    }
}
