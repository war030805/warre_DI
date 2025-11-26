package be.kdg.java.api.dto.game;

import be.kdg.java.domain.game.Game;

public record GameDto(int id, String name) {

    public static GameDto fromDomain(Game game) {
        return new GameDto(
                game.getGameId().id(),
                game.getName()
        );
    }
}
