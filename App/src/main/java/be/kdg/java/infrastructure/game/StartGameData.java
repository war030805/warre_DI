package be.kdg.java.infrastructure.game;

import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;

import java.util.HashMap;

import static be.kdg.java.domain.game.GameId.getNextId;


public class StartGameData {

    private final HashMap<GameId, Game> games = new HashMap<>();
    public StartGameData() {
        AddGame("marvel rivals");
        AddGame("gta 5");
        AddGame("gta 6 (hopelijk)");
        AddGame("red dead 2");
    }

    public HashMap<GameId, Game> getGames() {
        return games;
    }

    private void AddGame(String username) {
        var gameId = getNextId();
        games.put(gameId, new Game(gameId, username));
    }
}
