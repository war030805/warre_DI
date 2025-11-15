package be.kdg.java.components;

public class Test3 {
    private Test4 test4;
    public Test3(Test4 test4) {
        this.test4 = test4;
    }

    public void hallo() {
        System.out.println("hallo van test3");
        test4.hallo();
    }
}
