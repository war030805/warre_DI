package be.kdg.java.annotations;

import be.kdg.java.scope.annotations.Singleton;
import be.kdg.java.scan.annotations.ComponentScan;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Singleton
@ComponentScan
public @interface AutoWarredApplication {
}
