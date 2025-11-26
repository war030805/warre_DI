package be.kdg.java.infrastructure.user;

import be.kdg.java.annotations.scope.Singleton;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.domain.user.UserRepository;

import java.util.HashMap;
import java.util.List;

@Singleton
public class InMemUserRepository implements UserRepository {

    private final HashMap<UserId, User> users = new HashMap<>();

    public InMemUserRepository(StartUserData startUserData) {
        users.putAll(startUserData.getUsers());
    }


    @Override
    public void save(User user) {
        users.put(user.getUserId(), user);
    }

    @Override
    public List<User> getAllUsers() {
        return users.values().stream().toList();
    }

    @Override
    public User findById(UserId userId) {
        return users.get(userId);
    }
}
