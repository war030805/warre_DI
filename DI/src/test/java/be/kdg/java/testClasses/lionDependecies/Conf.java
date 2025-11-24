package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Lion;

@Configuration
public class Conf {

    @Lion
    public TestDep1 testDep1() {
        return new TestDep1();
    }
}
