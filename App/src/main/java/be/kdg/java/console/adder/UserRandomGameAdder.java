package be.kdg.java.console.adder;

import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.domain.user.UserId;

import java.util.Random;

public class UserRandomGameAdder implements UserGameAdder {
    private static final String name = "name";
    private static final String email = "email";

    private final UserService userService;
    private final GameService gameService;
    private final Random random;

    public UserRandomGameAdder(UserService userService, GameService gameService, Random random) {
        this.userService = userService;
        this.gameService = gameService;
        this.random = random;
    }

    @Override
    public UserId addUserAndGame() {
        var game=gameService.getAllGames().get(random.nextInt(gameService.getAllGames().size()));

        var user=userService.createUser(name, email);

        userService.addGameToUser(user.getUserId(), game.getGameId());

        return user.getUserId();
    }
}
