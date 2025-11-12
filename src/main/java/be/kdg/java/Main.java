package be.kdg.java;

import be.kdg.java.di.Storage;
import be.kdg.java.di.WarreController;
import io.github.classgraph.ClassGraph;

import java.util.Arrays;


public class Main {
    static void main() {
        Storage s = new Storage();
        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages("be.kdg.java")
                .scan()) {

            s.addAll(scanResult.getClassesWithAnnotation(WarreController.class.getName()));

            for (var ci : scanResult.getClassesWithAnnotation(WarreController.class.getName())) {

                System.out.println("Class: " + ci.getName());
                var constructors = ci.getConstructorInfo();
                constructors.forEach(ctorInfo -> {
                    System.out.println("  " + ctorInfo.getModifiersStr() + " " + ci.getSimpleName()
                            + Arrays.toString(ctorInfo.getParameterInfo()));
                    Arrays.stream(ctorInfo.getParameterInfo()).forEach(p -> {
                        System.out.println("    param: " + p.getTypeDescriptor().toString()
                                + "  annotations=" + p.getAnnotationInfo());
                    });
                });
            }
        }


    }
}
