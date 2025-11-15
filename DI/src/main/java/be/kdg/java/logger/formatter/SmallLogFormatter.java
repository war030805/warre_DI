package be.kdg.java.logger.formatter;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class SmallLogFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        LocalDateTime ldt = LocalDateTime.now();
        String message= MessageFormat.format(record.getMessage(), record.getParameters());
        return String.format("%s [%s] melding: %s%n",ldt,record.getLevel(),message);
    }
}
