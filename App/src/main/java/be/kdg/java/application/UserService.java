package be.kdg.java.application;

import be.kdg.java.annotations.Component;
import be.kdg.java.api.dto.user.UserWithGamesDto;
import be.kdg.java.domain.game.Game;
import be.kdg.java.domain.game.GameId;
import be.kdg.java.domain.game.GameRepository;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.domain.user.UserRepository;

import java.util.List;

@Component
public class UserService {
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public UserService(UserRepository userRepository, GameRepository gameRepository) {
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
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
        Game game= gameRepository.findById(gameId);

        var user= userRepository.findById(userId);

        user.addGame(game);
        userRepository.save(user);

        List<Game> games= gameRepository.findAllById(user.getGames());

        return UserWithGamesDto.fromDomain(user, games);
    }
}
