package be.kdg.java.config;

import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Value;

@Configuration
public class ConfUserSettings {


    @Value("userNameMaxLengt")
    public void setUserMaxLength(int maxLength) {

    }

}
