package be.kdg.java.components;

import be.kdg.java.annotations.Cacheable;
import be.kdg.java.annotations.Component;

@Component
public class Test {
    private Test2 test2;
    public Test(Test2 test2) {
        this.test2 = test2;
    }

    @Cacheable
    public int number(int i) {
        return i+1;
    }

    public void hallo() {
        System.out.println("hallo van test");
        test2.hallo();
    }
}


