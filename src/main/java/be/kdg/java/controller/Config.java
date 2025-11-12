package be.kdg.java.controller;

import be.kdg.java.di.annotations.Configuration;
import be.kdg.java.di.annotations.Lion;

@Configuration
public class Config {

    @Lion
    public Test3 test3() {
        return new Test3(1);
    }
}
