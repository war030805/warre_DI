package be.kdg.java.domain.user;

import be.kdg.java.annotations.scope.Singleton;

import java.util.List;

@Singleton
public interface UserRepository {
    void save(User user);

    List<User> getAllUsers();

    User findById(UserId userId);
}
