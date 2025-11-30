package be.kdg.java.infrastructure.user;

import be.kdg.java.scope.annotations.Singleton;
import be.kdg.java.domain.user.User;
import be.kdg.java.domain.user.UserId;

import java.util.HashMap;

import static be.kdg.java.domain.user.UserId.getNextId;

@Singleton
public class StartUserData {

    private final HashMap<UserId, User> users = new HashMap<>();
    public StartUserData() {
        AddUser("Adrianna Jessie");
        AddUser("Adrianna Jessie");
        AddUser("Chasity Reuben");
        AddUser("Weirdwolf Viewfinder");
    }

    public HashMap<UserId, User> getUsers() {
        return users;
    }

    private void AddUser(String username) {
        var userId = getNextId();
        users.put(userId, new User(userId, username));
    }
}
