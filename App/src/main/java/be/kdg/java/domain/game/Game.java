package be.kdg.java.domain.game;

public class Game {
    private final GameId gameId;
    private String name;

    public Game(GameId gameId, String name) {
        this.gameId = gameId;
        this.name = name;
    }

    public GameId getGameId() {
        return gameId;
    }

    public String getName() {
        return name;
    }
}
