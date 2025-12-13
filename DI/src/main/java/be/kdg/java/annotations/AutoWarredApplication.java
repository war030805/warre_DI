package be.kdg.java.annotations;

import be.kdg.java.dependency.annotations.Configuration;
import be.kdg.java.scan.annotations.ComponentScan;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Configuration
@ComponentScan
@Target(ElementType.TYPE)
public @interface AutoWarredApplication {
}
