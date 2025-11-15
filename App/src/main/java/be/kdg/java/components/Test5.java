package be.kdg.java.components;

import be.kdg.java.annotations.Component;

@Component
public class Test5 implements TestInterface{
    private TestInterface2 testInterface2;
    public Test5(TestInterface2 testInterface) {
        this.testInterface2 = testInterface;
    }

    @Override
    public void hallo() {
        System.out.println("hallo van test5 van TestInterface");
        testInterface2.hallo();
    }
}
