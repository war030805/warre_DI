package be.kdg.java.annotations;


import be.kdg.java.annotations.scope.Singleton;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Singleton
@Retention(RetentionPolicy.RUNTIME)
public @interface Configuration {
}
