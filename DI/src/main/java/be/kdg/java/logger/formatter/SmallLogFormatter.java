package be.kdg.java.logger.formatter;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class SmallLogFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        LocalDateTime ldt = LocalDateTime.now();
        if (record.getMessage()==null || record.getMessage().isEmpty()) {
            return "";
        }
        String message= MessageFormat.format(record.getMessage(), record.getParameters());
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("%s: %s [%s]: %s%n",ldt,record.getLevel(), record.getLoggerName(),message));

        Throwable thrown = record.getThrown();
        if (thrown != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            thrown.printStackTrace(pw);
            pw.flush();
            sb.append(sw);
        }

        return sb.toString();
    }
}
