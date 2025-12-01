package be.kdg.java.application;

import be.kdg.java.interception.logged.annotations.Logged;
import be.kdg.java.scope.annotations.Transient;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.game.GameRepository;

import java.util.List;

@Transient
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Logged
    public Game createGame(String name) {
        var game= new Game(GameId.getNextId(), name);

        gameRepository.save(game);

        return game;
    }

    public Game findById(GameId gameId) {
        return gameRepository.findById(gameId);
    }

    public List<Game> findAllById(List<GameId> games) {
        return gameRepository.findAllById(games);
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }
}
