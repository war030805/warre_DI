package be.kdg.java.components;

import be.kdg.java.annotations.Cacheable;
import be.kdg.java.annotations.Component;
import be.kdg.java.logger.AutoWarredLogger;

@Component
public class Test {

    private static AutoWarredLogger logger= AutoWarredLogger.getLogger(Test.class);
    private Test2 test2;
    public Test(Test2 test2, Test3 test3) {
        this.test2 = test2;
    }

    @Cacheable
    public int number(int i) {
        return i+1;
    }

    public void hallo() {
        System.out.println("hallo van test");
        test2.hallo();

        logger.error("error", new Throwable());
    }
}


