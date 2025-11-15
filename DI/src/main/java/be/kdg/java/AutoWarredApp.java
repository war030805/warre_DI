package be.kdg.java;

import be.kdg.java.exceptions.StartupException;
import be.kdg.java.logger.LogConfigure;
import be.kdg.java.storage.Storage;
import be.kdg.java.scan.ComponentScanner;

public class AutoWarredApp {

    private static AutoWarredApp instance;
    private Storage storage;

    public AutoWarredApp(Storage storage) {
        this.storage = storage;
    }

    public static void run(Class<?> clazz) {
        if (instance != null) {
            throw new StartupException("AutoWarredApp already running");
        }
        instance=new AutoWarredApp(ComponentScanner.scanComponents(clazz));

        LogConfigure.configure();
    }



}
