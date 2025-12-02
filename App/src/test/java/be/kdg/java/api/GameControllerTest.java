package be.kdg.java.api;

import be.kdg.java.TestHelper;
import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.test.annotations.FullAutoWarredTest;
import be.kdg.java.test.http.HttpTestClient;
import org.junit.jupiter.api.Test;

import java.io.IOException;

@FullAutoWarredTest
public class GameControllerTest {
    private final HttpTestClient httpTestClient;

    private final TestHelper testHelper;

    public GameControllerTest(HttpTestClient httpTestClient, TestHelper testHelper) {
        this.httpTestClient = httpTestClient;
        this.testHelper = testHelper;
    }

    @Test
    void shouldGetAllGames() throws IOException, InterruptedException {
        var method = RequestMethod.GET;
        var url= "/api/games";
        MediaType contentType= null, accept= MediaType.JSON;
        Object body = null;
        var response=httpTestClient.request(HttpRequest.create(method, url, contentType, body, accept));

        response.
    }
}