package be.kdg.java.scan.annotations;

import be.kdg.java.dependency.annotations.Component;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface ComponentScan {
    String value() default "";
}
