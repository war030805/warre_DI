package be.kdg.java.api.dto.user;

import be.kdg.java.domain.user.User;

public record UserDto (int id, String username, String email) {

    public static UserDto fromDomain(User user) {
        return new UserDto(
                user.getUserId().id(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
