package be.kdg.java.value.annotations;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Value {
    String value();
    String defaultValue() default "";
}
