package be.kdg.java.infrastructure.user;

import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;
import be.kdg.java.domain.user.UserRepository;
import be.kdg.java.interception.logged.annotations.Logged;
import be.kdg.java.scope.annotations.Singleton;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class InMemUserRepository implements UserRepository {

    private final Map<UserId, User> users = new ConcurrentHashMap<>();


    @Logged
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
