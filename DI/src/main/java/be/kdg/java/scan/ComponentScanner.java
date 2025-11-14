package be.kdg.java.scan;

import be.kdg.java.ComponentStorage;
import be.kdg.java.Storage;
import be.kdg.java.annotations.AutoWarredApplication;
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

        var scanCom=clazz.getAnnotation(ComponentScan.class);
        var app= clazz.getAnnotation(AutoWarredApplication.class);

        if (scanCom == null && app == null) {
            throw new NotExistsException("Component scan annotation not found");
        }

        var packagee=clazz.getPackage().getName();
        if (scanCom!=null && scanCom.value().isBlank()) {
            packagee=scanCom.value();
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
        var componentsToScan=components.values().stream()
                .filter(c -> !c.hasAnnotation(AutoWarredApplication.class))
                .filter(c -> c.hasAnnotation(ComponentScan.class))
                .filter(c -> !componentsScanned.contains(c))
                .toList();

        componentsScanned.addAll(componentsToScan);

        return componentsScanned.parallelStream()
                .map(c -> scanComponents(c.loadClass()))
                .toList();
    }
}
