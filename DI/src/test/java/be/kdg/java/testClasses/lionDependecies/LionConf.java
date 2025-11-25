package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.annotations.Configuration;
import be.kdg.java.annotations.Lion;

@Configuration
public class LionConf {

    @Lion
    public LionTestDep2 testDep2() {
        return new LionTestDep2();
    }
}
