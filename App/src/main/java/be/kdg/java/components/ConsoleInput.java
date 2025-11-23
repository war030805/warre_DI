package be.kdg.java.components;

import be.kdg.java.annotations.ConsoleInputMapping;
import be.kdg.java.annotations.controller.ConsoleController;

@ConsoleController
public class ConsoleInput {

    @ConsoleInputMapping("test")
    public void test(Test test) {
        System.out.println("test");
        test.hallo();
    }
}
