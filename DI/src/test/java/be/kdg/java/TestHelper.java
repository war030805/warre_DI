package be.kdg.java;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

public class TestHelper {

    public static ScanResult scanPackage(String packageName) {
        return new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages(packageName)
                .scan();
    }

    public static void restStatic() {

    }
}
