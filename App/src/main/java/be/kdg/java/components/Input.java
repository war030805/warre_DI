package be.kdg.java.components;

import be.kdg.java.annotations.ConsoleInputMapping;
import be.kdg.java.annotations.controller.Controller;

@Controller
public class Input {

    @ConsoleInputMapping("test")
    public void test(Test test) {
        System.out.println("test");
        test.hallo();
    }
}
