package be.kdg.java.config;

import be.kdg.java.dependecy.annotations.Configuration;
import be.kdg.java.dependecy.lion.Lion;
import be.kdg.java.infrastructure.game.StartGameData;

@Configuration
public class AppConfig {

    @Lion
    public StartGameData getStartGameData() {
        return new StartGameData();
    }

}
