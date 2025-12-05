package be.kdg.java.testClasses.listLions;

import be.kdg.java.dependecy.annotations.Configuration;
import be.kdg.java.dependecy.lion.Lion;

@Configuration
public class LionConf {
    @Lion
    public LionTestDep makeLion1() {
        return new LionTestDep(1);
    }

    @Lion
    public LionTestDep makeLion2() {
        return new LionTestDep(2);
    }
}
