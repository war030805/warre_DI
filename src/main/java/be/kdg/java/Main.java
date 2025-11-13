package be.kdg.java;

import be.kdg.java.controller.Test;
import be.kdg.java.di.Storage;
import be.kdg.java.di.annotations.Component;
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
            Storage s = new Storage(scanResult.getClassesWithAnnotation(Component.class).getStandardClasses());

            var c=(Test) s.makeObject("be.kdg.java.controller.Test");

            c.number(3);
            c.number(4);
            c.number(4);
            System.out.println(c);
        }


    }
}
