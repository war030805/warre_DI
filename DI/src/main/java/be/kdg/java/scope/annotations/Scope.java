package be.kdg.java.scope.annotations;

import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.scope.Scopes;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Component
@Retention(RetentionPolicy.RUNTIME)
public @interface Scope {
    Scopes scope();
}
