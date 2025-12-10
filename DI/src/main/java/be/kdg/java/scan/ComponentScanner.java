package be.kdg.java.scan;

import be.kdg.java.AutoWarredApp;
import be.kdg.java.annotations.AutoWarredApplication;
import be.kdg.java.dependency.exceptions.NotExistsException;
import be.kdg.java.scan.annotations.ComponentScan;
import be.kdg.java.storage.Storage;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;

import java.util.LinkedList;
import java.util.List;

public abstract class ComponentScanner {
    public static Storage scanComponents(Class<?> clazz) {
        var packageName=clazz.getPackage().getName();

        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages(packageName, AutoWarredApp.class.getPackageName())
                .scan()) {

            var componentScanners=scanResult.getClassesWithAnnotation(ComponentScan.class.getName()).getStandardClasses();

            var extraToScan= new LinkedList<>(scanWithComponentScannerValues(componentScanners));

            extraToScan.add(packageName);
            extraToScan.add(AutoWarredApp.class.getPackageName());

            var extraToScanArray= extraToScan.toArray(String[]::new);

            try (var allScanResult = new ClassGraph()
                    .enableClassInfo()
                    .enableAnnotationInfo()
                    .enableFieldInfo()
                    .enableMethodInfo()
                    .acceptPackages(extraToScanArray)
                    .scan()) {

                return new Storage(allScanResult);
            }

        }

    }

    public static List<String> scanWithComponentScannerValues(ClassInfoList componentScanners) {
        return componentScanners
                .stream()
                .filter(c -> !c.hasAnnotation(AutoWarredApplication.class))
                .map(a -> {
                    var componentScanAn= a.loadClass().getAnnotation(ComponentScan.class);
                    return componentScanAn.value();
                })
                .toList();
    }
}
