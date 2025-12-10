package be.kdg.java.testClasses.moreThenOneLion;

import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.dependency.lion.Lion;

@Configuration
public class ALionConf1 {
    @Lion
    public CComponent makeCComponent() {
        return new CComponent();
    }

    @Lion
    public FComponent makeFComponent(CComponent cComponent) {
        return new FComponent();
    }

    @Lion
    public CComponent makeCComponent2() {
        return new CComponent();
    }
}
