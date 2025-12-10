package be.kdg.java.console;

import be.kdg.java.console.adder.UserGameAdder;
import be.kdg.java.console.adder.UserRandomGameAdder;
import be.kdg.java.listeners.console.annotations.ConsoleInputMapping;
import be.kdg.java.listeners.console.annotations.ConsoleController;
import be.kdg.java.api.dto.user.UserWithGamesDto;
import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.console.adder.UserAllGameAdder;
import be.kdg.java.logger.AutoWarredLogger;

import java.util.List;

@ConsoleController
public class ConsoleUserGameController {
    private static final AutoWarredLogger logger=AutoWarredLogger.getLogger(ConsoleUserGameController.class);
    private final UserService userService;

    public ConsoleUserGameController(UserService userService) {
        this.userService = userService;
    }

    @ConsoleInputMapping("makeUserWithAllGames")
    public void userWithAllGames(UserAllGameAdder userAllGameAdder) {
        var userId=userAllGameAdder.addUserAndGame();
        UserWithGamesDto userWithGamesDto=userService.getUserWithGames(userId);

        logger.info("new user with Games: "+userWithGamesDto);
    }

    @ConsoleInputMapping("makeUserWithRandomGame")
    public void userWithRandomGame(UserRandomGameAdder userRandomGameAdder) {
        var userId=userRandomGameAdder.addUserAndGame();
        UserWithGamesDto userWithGamesDto=userService.getUserWithGames(userId);

        logger.info("new user with Games: "+userWithGamesDto);
    }

    @ConsoleInputMapping("allUserGameAdder")
    public void allUserGameAdder(List<UserGameAdder> userGameAdders) {
        userGameAdders.forEach(userGameAdder->{
            var userId=userGameAdder.addUserAndGame();
            UserWithGamesDto userWithGamesDto=userService.getUserWithGames(userId);

            logger.info("new user with Games: "+userWithGamesDto);
        });
    }
}
