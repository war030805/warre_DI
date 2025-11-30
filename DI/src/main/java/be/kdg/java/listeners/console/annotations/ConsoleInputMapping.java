package be.kdg.java.listeners.console.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ConsoleInputMapping {
    String value() default "";
}
