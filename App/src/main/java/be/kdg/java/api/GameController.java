package be.kdg.java.api;

import be.kdg.java.annotations.Autowired;
import be.kdg.java.annotations.RequestBody;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.annotations.requestMapping.RequestMapping;
import be.kdg.java.api.dto.game.CreateGameDto;
import be.kdg.java.api.dto.game.GameDto;
import be.kdg.java.api.dto.user.CreateUserDto;
import be.kdg.java.api.dto.user.UserDto;
import be.kdg.java.application.GameService;
import be.kdg.java.application.UserService;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.user.User;
import be.kdg.java.listeners.http.request.data.RequestMethod;

@RestController
@RequestMapping(path = "/api/game")
public class GameController {
    private final GameService gameService;

    @Autowired
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @RequestMapping(method = RequestMethod.POST)
    public GameDto makeGame(
            @RequestBody CreateGameDto createGame
    ) {
        Game game=gameService.createGame(createGame.name());

        return GameDto.fromDomain(game);
    }
}
