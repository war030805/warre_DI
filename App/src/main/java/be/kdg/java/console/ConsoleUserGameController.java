package be.kdg.java.console;

import be.kdg.java.listeners.console.annotations.ConsoleInputMapping;
import be.kdg.java.listeners.console.annotations.ConsoleController;
import be.kdg.java.api.dto.user.UserWithGamesDto;
import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.console.adder.UserAllGameAdder;
import be.kdg.java.logger.AutoWarredLogger;

@ConsoleController
public class ConsoleUserGameController {
    private static final AutoWarredLogger logger=AutoWarredLogger.getLogger(ConsoleUserGameController.class);
    private final UserService userService;

    private GameService gameService;

    public ConsoleUserGameController(UserService userService, GameService gameService) {
        this.userService = userService;
        this.gameService = gameService;
    }

    @ConsoleInputMapping("/makeUserWithAllGames")
    public void userWithGameService(UserAllGameAdder userAllGameAdder) {
        var userId=userAllGameAdder.addUserAndGame();
        UserWithGamesDto userWithGamesDto=userService.getUserWithGames(userId);

        logger.info("new user with Games: "+userWithGamesDto);
    }
}
