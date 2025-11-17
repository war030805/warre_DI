package be.kdg.java.components;

import be.kdg.java.annotations.Component;

@Component
public class Test2 {
    private Test3 test3;
    public Test2(Test3 test3, Test4 test4) {
        this.test3 = test3;
    }

    public void hallo() {
        System.out.println("hallo van test2");
        test3.hallo();
    }
}

