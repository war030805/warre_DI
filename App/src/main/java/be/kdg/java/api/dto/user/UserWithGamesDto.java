package be.kdg.java.api.dto.user;

import be.kdg.java.api.dto.game.GameDto;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.user.User;

import java.util.List;

public record UserWithGamesDto(String username, String email, List<GameDto> games) {

    public static UserWithGamesDto fromDomain(User user, List<Game> games) {
        return new UserWithGamesDto(
                user.getUsername(),
                user.getEmail(),
                games.stream()
                        .map(GameDto::fromDomain)
                        .toList()
        );
    }
}
