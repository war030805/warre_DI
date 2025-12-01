package be.kdg.java.logger;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AutoWarredLogger {
    public final Logger logger;
    public final Class<?> owNerClass;

    private AutoWarredLogger(Class<?> clazz) {
        owNerClass = clazz;
        logger = Logger.getLogger(clazz.getName());
    }

    public static AutoWarredLogger getLogger(Class<?> clazz) {
        return new AutoWarredLogger(clazz);
    }
    public void error(String message, Throwable cause) {
        logger.log(Level.SEVERE, message, cause);
    }
    public void error(Throwable cause) {
        error(cause.getMessage()==null? " " : cause.getMessage(), cause);
    }
    public void warn(String message) {
        logger.log(Level.WARNING, message);
    }

    public void info(String message) {
        logger.log(Level.INFO, message);
    }

    public void debug(String message) {
        logger.log(Level.INFO, message);
    }
}
