package be.kdg.java.scope.annotations;

import be.kdg.java.scope.Scopes;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Scope(scope = Scopes.SINGLETON)
public @interface Singleton {
}
