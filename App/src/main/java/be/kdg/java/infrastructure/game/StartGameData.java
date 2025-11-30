package be.kdg.java.infrastructure.game;

import be.kdg.java.afterAppStartUp.annotations.AfterAppStartUp;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;

import java.util.HashMap;

import static be.kdg.java.domain.game.GameId.getNextId;


public class StartGameData {

    private final InMemGameRepository inMemGameRepository;

    public StartGameData(InMemGameRepository inMemGameRepository) {
        this.inMemGameRepository = inMemGameRepository;
    }

    private void AddGame(String username) {
        var gameId = getNextId();
        inMemGameRepository.save(new Game(gameId, username));
    }

    @AfterAppStartUp
    public void addGames() {
        AddGame("marvel rivals");
        AddGame("gta 5");
        AddGame("gta 6 (hopelijk)");
        AddGame("red dead 2");
    }
}
