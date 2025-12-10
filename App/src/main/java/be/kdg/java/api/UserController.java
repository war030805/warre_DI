package be.kdg.java.api;

import be.kdg.java.dependency.annotations.Autowired;
import be.kdg.java.listeners.http.request.annotations.PathVariable;
import be.kdg.java.listeners.http.request.annotations.RequestBody;
import be.kdg.java.listeners.http.annotations.RestController;
import be.kdg.java.listeners.http.request.annotations.RequestMapping;
import be.kdg.java.api.dto.user.CreateUserDto;
import be.kdg.java.api.dto.user.UserDto;
import be.kdg.java.api.dto.user.UserWithGamesDto;
import be.kdg.java.application.UserService;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.listeners.http.request.data.RequestMethod;

import java.util.List;

@RestController
@RequestMapping(path = "/api/user")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(method = RequestMethod.POST)
    public UserDto makeUser(
            @RequestBody CreateUserDto createUser

    ) {
        User user=userService.createUser(createUser.username(), createUser.email());

        return UserDto.fromDomain(user);
    }

    @RequestMapping(method = RequestMethod.GET)
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(UserDto::fromDomain)
                .toList();
    }

    @RequestMapping(path = "/{userId}/game/{gameId}", method = RequestMethod.PUT)
    public UserWithGamesDto addGameToUser(
            @PathVariable("userId") int userId,
            @PathVariable("gameId") int gameId
    ) {
        return userService.addGameToUser(new UserId(userId), new GameId(gameId));
    }

    @RequestMapping(path = "/game", method = RequestMethod.GET)
    public List<UserWithGamesDto> getAllUsersWithGames() {
        return userService.getAllUsersWithGames();
    }
}
