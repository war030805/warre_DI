package be.kdg.java.components;

import be.kdg.java.annotations.Cacheable;
import be.kdg.java.annotations.Component;

@Component
public class Test {
    public Test(Test2 test2) {
    }

    @Cacheable
    public int number(int i) {
        return i+1;
    }
}


