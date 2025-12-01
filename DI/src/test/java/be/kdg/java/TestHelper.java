package be.kdg.java;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.interception.InterceptionManager;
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

    public static AutoWarredClassInfo createClassInfo(ScanResult scanResult, String fullClassName) {
        return AutoWarredClassInfo.create(scanResult.getClassInfo(fullClassName));
    }


    public static Object addIntercept(Object intercept, Class<?>[] paramTypes, Object[] args, ScanResult scanResult) {
        return InterceptionManager.addIntercept(
                intercept,
                paramTypes,
                args,
                TestHelper.createClassInfo(scanResult, intercept.getClass().getName())
        );
    }


}
