package be.kdg.java.infrastructure.user;

import be.kdg.java.afterAppStartUp.annotations.AfterAppStartUp;
import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.domain.user.User;

import static be.kdg.java.domain.user.UserId.getNextId;

@Component
public class StartUserData {

    private final InMemUserRepository inMemUserRepository;
    public StartUserData(InMemUserRepository inMemUserRepository) {
        this.inMemUserRepository = inMemUserRepository;
    }


    public void AddUser(String username) {
        var userId = getNextId();
        inMemUserRepository.save(new User(userId, username));
    }

    @AfterAppStartUp
    public void addUsers() {
        AddUser("Adrianna Jessie");
        AddUser("Adrianna Jessie");
        AddUser("Chasity Reuben");
        AddUser("Weirdwolf Viewfinder");
    }

}
