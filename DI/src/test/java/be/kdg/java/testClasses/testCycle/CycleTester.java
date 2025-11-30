package be.kdg.java.testClasses.testCycle;

import be.kdg.java.dependecy.annotations.Component;

@Component
public class CycleTester {
    public CycleTester(CycleTester cycleTester) {

    }
}
