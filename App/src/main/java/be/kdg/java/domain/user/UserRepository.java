package be.kdg.java.domain.user;

import be.kdg.java.scope.annotations.Singleton;

import java.util.List;

@Singleton
public interface UserRepository {
    void save(User user);

    List<User> getAllUsers();

    User findById(UserId userId);
}
