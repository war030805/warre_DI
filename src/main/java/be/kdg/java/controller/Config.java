package be.kdg.java.controller;

import be.kdg.java.di.annotations.Cacheable;
import be.kdg.java.di.annotations.Configuration;
import be.kdg.java.di.annotations.Lion;

@Configuration
public class Config {

    @Cacheable
    @Lion
    public Test3 makeTest3(Test4 test4) {
        return new Test3(test4);
    }
}
