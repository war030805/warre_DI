package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Lion;

@Configuration
public class Conf {

    @Lion
    public TestDep2 testDep2() {
        return new TestDep2();
    }
}
