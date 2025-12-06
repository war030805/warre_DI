package be.kdg.java;

import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.game.GameRepository;

@Component
public class TestHelper {

    public final GameRepository gameRepository;


    public TestHelper(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public void reset() {
        gameRepository.deleteAll();
    }

    public Game createGame(String name) {
        var game= new Game(GameId.getNextId(),name);
        gameRepository.save(game);
        return game;
    }
}
