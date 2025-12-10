package be.kdg.java.testClasses.lionDependecies;

import be.kdg.java.dependency.annotations.Component;

@Component
public class LionTestDep1 {
    private LionTestDep2 lionTestDep2;

    public LionTestDep1(LionTestDep2 lionTestDep2) {
        this.lionTestDep2 = lionTestDep2;
    }
}
