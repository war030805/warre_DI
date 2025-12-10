package be.kdg.java.listeners.annotations;

import be.kdg.java.dependency.annotations.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Component
@Target(ElementType.TYPE)
public @interface Controller {
}
