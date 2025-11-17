package be.kdg.java.annotations.scope;

import be.kdg.java.annotations.Component;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface Singleton {
}
