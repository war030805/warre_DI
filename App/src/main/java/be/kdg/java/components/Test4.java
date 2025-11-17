package be.kdg.java.components;

import be.kdg.java.annotations.scope.Transient;

@Transient
public class Test4 {
    private final TestInterface testInterface;
    public Test4(TestInterface testInterface) {
        this.testInterface = testInterface;
    }

    public void hallo() {
        System.out.println("hallo van test4");
        testInterface.hallo();
    }
}

