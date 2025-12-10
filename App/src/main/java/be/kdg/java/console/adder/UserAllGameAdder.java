package be.kdg.java.console.adder;

import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.user.UserId;

import java.util.List;

@Component
public class UserAllGameAdder implements UserGameAdder {
    private static final String name = "name";
    private static final String email = "email";

    private final UserService userService;
    private final GameService gameService;

    public UserAllGameAdder(UserService userService, GameService gameService) {
        this.userService = userService;
        this.gameService = gameService;
    }

    @Override
    public UserId addUserAndGame() {
        var user= userService.createUser(name,email);

        List<Game> games = gameService.getAllGames();

        userService.addAllGamesToUser(user.getUserId(), games.stream().map(Game::getGameId).toList());

        return user.getUserId();
    }


}
