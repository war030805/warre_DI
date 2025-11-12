package be.kdg.java;

import be.kdg.java.di.Storage;
import be.kdg.java.di.annotations.Controller;
import io.github.classgraph.ClassGraph;


public class Main {
    static void main() {

        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages("be.kdg.java")
                .scan()) {
            Storage s = new Storage(scanResult.getClassesWithAnnotation(Controller.class).getStandardClasses());

            var c=s.makeObject("be.kdg.java.controller.Test");
            var c2=s.makeObject("be.kdg.java.controller.Test");
            System.out.println(c);
        }


    }
}
