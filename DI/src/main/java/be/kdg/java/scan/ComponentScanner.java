package be.kdg.java.scan;

import be.kdg.java.AutoWarredApp;
import be.kdg.java.annotations.AutoWarredApplication;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.exceptions.NotExistsException;
import be.kdg.java.scan.annotations.ComponentScan;
import be.kdg.java.storage.ComponentStorage;
import be.kdg.java.storage.Storage;
import io.github.classgraph.ClassGraph;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class ComponentScanner {

    private static final Set<AutoWarredClassInfo> componentsScanned= new HashSet<>();
    public static Storage scanComponents(Class<?> clazz) {

        var scanCom=clazz.getAnnotation(ComponentScan.class);
        var app= clazz.getAnnotation(AutoWarredApplication.class);

        if (scanCom == null && app == null) {
            throw new NotExistsException("Component scan annotation not found");
        }

        var packagee=clazz.getPackage().getName();
        if (scanCom!=null && !scanCom.value().isBlank()) {
            packagee=scanCom.value();
        }



        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages(packagee, AutoWarredApp.class.getPackageName())
                .scan()) {

            return new Storage(scanResult);
        }

    }

    public static List<Storage> checkScanComponents(ComponentStorage components) {
        var componentsToScan=components.getAllValues().stream()
                .filter(c -> !c.hasAnnotation(AutoWarredApplication.class))
                .filter(c -> c.hasAnnotation(ComponentScan.class))
                .filter(c -> !componentsScanned.contains(c))
                .toList();

        componentsScanned.addAll(componentsToScan);

        return componentsToScan.stream()
                .map(c -> scanComponents(c.loadClass()))
                .toList();
    }
}
