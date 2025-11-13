package be.kdg.java.scan;

import be.kdg.java.Storage;
import be.kdg.java.annotations.Component;
import io.github.classgraph.ClassGraph;

public class ComponentScanner {
    public static Storage scanComponents(Class<?> clazz) {
        var packagee=clazz.getPackage().getName();
        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages(packagee)
                .scan()) {
            return new Storage(scanResult.getClassesWithAnnotation(Component.class).getStandardClasses());
        }
    }
}
