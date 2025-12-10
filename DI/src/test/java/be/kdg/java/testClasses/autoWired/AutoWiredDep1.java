package be.kdg.java.testClasses.autoWired;

import be.kdg.java.dependency.annotations.Autowired;
import be.kdg.java.dependency.annotations.Component;

@Component
public class AutoWiredDep1 {
    private AutoWiredDep2 autoWiredDep2;
    public AutoWiredDep1(){

    }

    @Autowired
    public AutoWiredDep1(AutoWiredDep2 autoWiredDep2){
        this.autoWiredDep2 = autoWiredDep2;
    }

}
