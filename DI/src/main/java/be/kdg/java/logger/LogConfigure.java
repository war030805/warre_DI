package be.kdg.java.logger;

import be.kdg.java.logger.formatter.SmallLogFormatter;

import java.util.logging.*;

public abstract class LogConfigure {

    public static void configure() {
        // Reset alle bestaande JUL-configuratie
        LogManager.getLogManager().reset();

        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(Level.ALL);


        Handler infoConsoleHandler = new StreamHandler(System.out, new SmallLogFormatter()) {
            @Override
            public synchronized void publish(LogRecord record) {
                super.publish(record);
                flush(); // heel belangrijk, anders zie je soms niks
            }
        };
        infoConsoleHandler.setLevel(Level.INFO); // INFO, WARNING, SEVERE
        rootLogger.addHandler(infoConsoleHandler);

        Handler errorConsoleHandler = new StreamHandler(System.err, new SmallLogFormatter()) {
            @Override
            public synchronized void publish(LogRecord record) {
                super.publish(record);
                flush(); // heel belangrijk, anders zie je soms niks
            }
        };

        infoConsoleHandler.setFilter(record -> record.getLevel().intValue() < Level.SEVERE.intValue());

        errorConsoleHandler.setLevel(Level.SEVERE);
        rootLogger.addHandler(errorConsoleHandler);
    }
}
