package org.example.logging;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.helpers.MessageFormatter;

public final class LoggerWrapper {

    private final Logger log;

    private LoggerWrapper(Class<?> clazz){
        this.log = LoggerFactory.getLogger(clazz);
    }

    public static LoggerWrapper get(Class<?> clazz){
        return new LoggerWrapper(clazz);
    }

    public void info(String message, Object... args){
        if (log.isInfoEnabled()) {
            log.info(format(message, args));
        }
    }
    public void debug(String message, Object... args) {
        if (log.isDebugEnabled()) {
            log.debug(format(message, args));
        }
    }
    public void error(String message, Object... args) {
        if (log.isErrorEnabled()) {
            log.error(format(message, args));
        }
    }
    public void error(Throwable t, String message, Object... args) {
        if (log.isErrorEnabled()) {
            log.error(format(message, args), t);
        }
    }

    private static String format(String message, Object... args) {
        return MessageFormatter.arrayFormat(message, args).getMessage();
    }
}
