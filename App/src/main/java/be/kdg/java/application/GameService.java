package be.kdg.java.application;

import be.kdg.java.annotations.Component;
import be.kdg.java.api.dto.user.CreateUserDto;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.game.GameRepository;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.domain.user.UserRepository;

@Component
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }


    public Game createGame(String name) {
        var game= new Game(GameId.getNextId(), name);

        gameRepository.save(game);

        return game;
    }
}
