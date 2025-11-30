package be.kdg.java.domain.user;

import be.kdg.java.config.ConfUserSettings;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;

import java.util.ArrayList;
import java.util.List;

public class User {
    private final UserId userId;
    private String username;
    private String email;

    private final List<GameId> games;

    public User(UserId userId, String username, String email, List<GameId> games) {
        if (username.length()> ConfUserSettings.getUserNameMaxLength()) {
            throw new IllegalArgumentException("Username too long");
        }

        this.username = username;
        this.email = email;
        this.games = games;
        this.userId = userId;
    }

    public User(UserId userId, String username, String email) {
        this(userId, username, email, new ArrayList<>());
    }
    public User(UserId userId, String username) {
        this(userId, username, String.format("%s@gmail.com", username));
    }

    public UserId getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public List<GameId> getGames() {
        return games;
    }

    public void addGame(Game game) {
        games.add(game.getGameId());
    }
}
