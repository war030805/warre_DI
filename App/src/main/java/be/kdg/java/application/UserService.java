package be.kdg.java.application;

import be.kdg.java.scope.annotations.Transient;
import be.kdg.java.api.dto.user.UserWithGamesDto;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.domain.user.UserRepository;

import java.util.List;

@Transient
public class UserService {
    private final UserRepository userRepository;

    private final GameService gameService;

    public UserService(UserRepository userRepository, GameService gameService) {
        this.userRepository = userRepository;
        this.gameService = gameService;
    }


    public User createUser(String username, String email) {
        var user= new User(UserId.getNextId(), username, email);

        userRepository.save(user);

        return user;
    }

    public List<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public UserWithGamesDto addGameToUser(UserId userId, GameId gameId) {
        Game game= gameService.findById(gameId);

        var user= userRepository.findById(userId);

        user.addGame(game);
        userRepository.save(user);

        List<Game> games= gameService.findAllById(user.getGames());

        return UserWithGamesDto.fromDomain(user, games);
    }

    public UserWithGamesDto getUserWithGames(UserId userId) {
        var user= userRepository.findById(userId);

        List<Game> games= gameService.findAllById(user.getGames());

        return UserWithGamesDto.fromDomain(user, games);
    }

    public List<UserWithGamesDto> getAllUsersWithGames() {
        var user= userRepository.getAllUsers();

        return user.stream()
                .map(u -> UserWithGamesDto.fromDomain(u, gameService.findAllById(u.getGames())))
                .toList();
    }

    public void addAllGamesToUser(UserId userId, List<GameId> list) {
        var user= userRepository.findById(userId);
        for (GameId gameId : list) {
            user.addGame(gameService.findById(gameId));
        }
        userRepository.save(user);
    }
}
