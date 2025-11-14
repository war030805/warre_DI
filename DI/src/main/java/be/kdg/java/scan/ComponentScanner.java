package be.kdg.java.scan;

import be.kdg.java.ComponentStorage;
import be.kdg.java.Storage;
import be.kdg.java.annotations.Component;
import be.kdg.java.annotations.ComponentScan;
import be.kdg.java.exceptions.NotExistsException;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ComponentScanner {

    private static final Set<ClassInfo> componentsScanned= new HashSet<>();
    public static Storage scanComponents(Class<?> clazz) {

        var scan=clazz.getAnnotation(ComponentScan.class);
        if (scan == null) {
            throw new NotExistsException("Component scan annotation not found");
        }

        var packagee=clazz.getPackage().getName();
        if (scan.value().isBlank()) {
            packagee=scan.value();
        }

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

    public static List<Storage> checkScanComponents(ComponentStorage components) {
        return components.values().parallelStream()
                .filter(c -> c.hasAnnotation(ComponentScan.class))
                .filter(c -> !componentsScanned.contains(c))
                .map(c -> {
                    componentsScanned.add(c);
                    return scanComponents(c.getClass());
                })
                .toList();
    }
}
