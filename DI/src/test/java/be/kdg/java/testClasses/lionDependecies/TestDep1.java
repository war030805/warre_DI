package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.annotations.Component;

@Component
public class TestDep1 {
    public TestDep1(TestDep2 testDep2) {
    }
}
