package be.kdg.java.components;


import be.kdg.java.annotations.Cacheable;
import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Lion;

@Configuration
public class Config {

    @Cacheable
    @Lion
    public Test3 makeTest3(Test4 test4) {
        return new Test3(test4);
    }

    @Lion
    public TestInterface2 makeTestInterface2() {
        return new Test6();
    }
}

