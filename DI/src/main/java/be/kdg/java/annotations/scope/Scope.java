package be.kdg.java.annotations.scope;

import be.kdg.java.annotations.Component;
import be.kdg.java.scope.Scopes;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Component
@Retention(RetentionPolicy.RUNTIME)
public @interface Scope {
    Scopes scope();
}
