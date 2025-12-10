package be.kdg.java.api;

import be.kdg.java.dependency.annotations.Autowired;
import be.kdg.java.listeners.http.request.annotations.RequestBody;
import be.kdg.java.listeners.http.annotations.RestController;
import be.kdg.java.listeners.http.request.annotations.RequestMapping;
import be.kdg.java.api.dto.game.CreateGameDto;
import be.kdg.java.api.dto.game.GameDto;
import be.kdg.java.application.GameService;
import be.kdg.java.domain.game.Game;
import be.kdg.java.listeners.http.request.data.RequestMethod;

import java.util.List;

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

    @RequestMapping(method = RequestMethod.GET)
    public List<GameDto> getAllGames() {
        List<Game> games=gameService.getAllGames();
        return games.stream()
                .map(GameDto::fromDomain)
                .toList();
    }
}
