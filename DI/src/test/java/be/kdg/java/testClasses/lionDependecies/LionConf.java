package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.dependency.lion.Lion;

@Configuration
public class LionConf {

    @Lion
    public LionTestDep2 testDep2() {
        return new LionTestDep2();
    }
}
