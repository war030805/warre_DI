package be.kdg.java.controller;

import be.kdg.java.di.annotations.Cacheable;
import be.kdg.java.di.annotations.Component;

@Component
public class Test {
    public Test(Test2 test2) {
    }

    @Cacheable
    public int number(int i) {
        return i+1;
    }
}
