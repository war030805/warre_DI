package be.kdg.java.testClasses.interfaceDependencies;

import be.kdg.java.dependency.annotations.Component;

@Component
public class InterfaceTestDep1 {

    private final InterfaceDep1 interfaceDep1;

    public InterfaceTestDep1(InterfaceDep1 interfaceDep1) {
        this.interfaceDep1 = interfaceDep1;
    }
}
