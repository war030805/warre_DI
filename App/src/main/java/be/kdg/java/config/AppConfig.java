package be.kdg.java.config;

import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.console.adder.UserGameAdder;
import be.kdg.java.console.adder.UserRandomGameAdder;
import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.dependency.lion.Lion;
import be.kdg.java.infrastructure.game.InMemGameRepository;
import be.kdg.java.infrastructure.game.StartGameData;

import java.util.Random;

@Configuration
public class AppConfig {

    @Lion
    public StartGameData getStartGameData(InMemGameRepository inMemGameRepository) {
        return new StartGameData(inMemGameRepository);
    }

    @Lion
    public UserGameAdder getUserRandomGameAdder(UserRandomGameAdder userRandomGameAdder) {
        return userRandomGameAdder;
    }

    @Lion
    public UserRandomGameAdder getUserRandomGameAdder(UserService userService, GameService gameService) {
        return new UserRandomGameAdder(userService, gameService, new Random());
    }
}
