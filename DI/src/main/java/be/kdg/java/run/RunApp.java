package be.kdg.java.run;

import be.kdg.java.Storage;
import be.kdg.java.scan.ComponentScanner;

public class RunApp {

    private static Storage storage;
    public static void run(Class<?> clazz) {
        storage= ComponentScanner.scanComponents(clazz);
    }
}
