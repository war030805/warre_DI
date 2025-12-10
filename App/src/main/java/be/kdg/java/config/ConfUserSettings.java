package be.kdg.java.config;

import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.value.annotations.Value;

@Configuration
public class ConfUserSettings {
    private static int userNameMaxLength;

    @Value("userNameMaxLengt")
    public void setUserMaxLength(int maxLength) {
        userNameMaxLength = maxLength;
    }

    public static int getUserNameMaxLength() {
        return userNameMaxLength;
    }
}
