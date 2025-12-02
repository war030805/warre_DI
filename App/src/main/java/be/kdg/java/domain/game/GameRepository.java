package be.kdg.java.domain.game;

import java.util.List;

public interface GameRepository {
    void save(Game game);

    Game findById(GameId gameId);

    List<Game> findAllById(List<GameId> games);

    List<Game> findAll();

    void deleteAll();
}
