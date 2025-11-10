package be.kdg.java;

import be.kdg.java.controller.WarreController;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;

import java.lang.reflect.Constructor;


public class Main {
    static void main() {
        try (var scanResult =
                     new ClassGraph()
                             .enableAllInfo()
                             .acceptPackages("be.kdg.java")
                             .scan()) {
            var controllers = scanResult
                    .getClassesWithAnnotation(WarreController.class);


            controllers.loadClasses();
            for (ClassInfo controller : controllers) {
                System.out.println(controller.loadClass().getName());

                controller.loadClass().getConstructors()
            }


            // GET
        }

    }
}
