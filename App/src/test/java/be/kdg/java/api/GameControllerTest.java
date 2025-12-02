package be.kdg.java.api;

import be.kdg.java.TestHelper;
import be.kdg.java.api.dto.game.GameDto;
import be.kdg.java.domain.game.Game;
import be.kdg.java.listeners.http.MediaType;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpStatus;
import be.kdg.java.test.annotations.FullAutoWarredTest;
import be.kdg.java.test.http.HttpTestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@FullAutoWarredTest
public class GameControllerTest {
    private final HttpTestClient httpTestClient;

    private final TestHelper testHelper;

    public GameControllerTest(HttpTestClient httpTestClient, TestHelper testHelper) {
        this.httpTestClient = httpTestClient;
        this.testHelper = testHelper;
    }

    @BeforeEach
    public void setup() {
        testHelper.reset();
    }

    @Test
    void shouldGetAllGames() throws IOException, InterruptedException {
        // arrange
        Game game1=testHelper.createGame("name1");
        Game game2=testHelper.createGame("name2");
        Game game3=testHelper.createGame("name3");


        var method = RequestMethod.GET;
        var url= "/api/game";
        MediaType contentType= null, accept= MediaType.JSON;
        Object body = null;

        // act
        var response=httpTestClient.request(method, url, contentType, body, accept);

        response.isStatusCode(HttpStatus.OK);
        response.bodyIsType(GameDto[].class);
        assertThat(response.body(GameDto[].class))
                .usingRecursiveComparison()
                .isEqualTo(new GameDto[]{
                        GameDto.fromDomain(game1),
                        GameDto.fromDomain(game2),
                        GameDto.fromDomain(game3)
                });
    }
}