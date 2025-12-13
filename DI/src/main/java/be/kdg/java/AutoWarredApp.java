package be.kdg.java;

import be.kdg.java.afterAppStartUp.AfterStartUpManager;
import be.kdg.java.exceptions.StartupException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.logger.LogConfigure;
import be.kdg.java.scan.ComponentScanner;
import be.kdg.java.storage.Storage;
import be.kdg.java.value.ValueStorage;

public class AutoWarredApp {
    private static AutoWarredLogger autoWarredLogger= AutoWarredLogger.getLogger(AutoWarredApp.class);
    private static AutoWarredApp instance;
    private final Storage storage;

    public AutoWarredApp(Storage storage) {
        this.storage = storage;
        addAllListeners();

    }

    private void addAllListeners() {
        storage.addAllListeners();
    }


    /**
     * the start of the application
     * @param clazz the start class
     */
    public static void run(Class<?> clazz) {
        if (instance != null) {
            throw new StartupException("AutoWarredApp already running");
        }

        ValueStorage.getInstance().read(clazz);

        LogConfigure.configure();

        instance=new AutoWarredApp(ComponentScanner.scanComponents(clazz));

        autoWarredLogger.info("AutoWarredApp started");

        AfterStartUpManager.run();
    }



}
