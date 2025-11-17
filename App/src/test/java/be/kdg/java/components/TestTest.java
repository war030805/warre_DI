package be.kdg.java.components;

import be.kdg.java.annotations.test.AutoWarredTest;
import org.junit.jupiter.api.Test;

@AutoWarredTest
public class TestTest {

    public be.kdg.java.components.Test testClass;
    public TestTest(be.kdg.java.components.Test test) {
        this.testClass = test;
    }

    @Test
    void test() {
        this.testClass.hallo();
    }
}