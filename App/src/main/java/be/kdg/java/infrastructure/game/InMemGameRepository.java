package be.kdg.java.infrastructure.game;

import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.game.GameRepository;
import be.kdg.java.interception.logged.annotations.Logged;
import be.kdg.java.scope.annotations.Singleton;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class InMemGameRepository implements GameRepository {
    private final Map<GameId, Game> games = new ConcurrentHashMap<>();

    public InMemGameRepository() {

    }

    @Logged
    @Override
    public void save(Game game) {
        games.put(game.getGameId(), game);
    }

    @Override
    public Game findById(GameId gameId) {
        return games.get(gameId);
    }

    @Override
    public List<Game> findAllById(List<GameId> games) {
        return games.stream()
                .filter(games::contains)
                .map(this.games::get)
                .toList();
    }

    @Override
    public List<Game> findAll() {
        return games.values().stream()
                .toList();
    }

    @Override
    public void deleteAll() {
        games.clear();
    }
}
