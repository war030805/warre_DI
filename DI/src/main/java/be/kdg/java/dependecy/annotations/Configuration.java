package be.kdg.java.dependecy.annotations;


import be.kdg.java.scope.annotations.Singleton;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Singleton
@Retention(RetentionPolicy.RUNTIME)
public @interface Configuration {
}
