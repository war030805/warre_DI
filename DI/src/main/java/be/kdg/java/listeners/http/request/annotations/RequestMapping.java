package be.kdg.java.listeners.http.request.annotations;

import be.kdg.java.listeners.http.request.data.RequestMethod;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD,  ElementType.TYPE})
public @interface RequestMapping {
    String[] path() default {};
    RequestMethod method() default RequestMethod.GET ;
}
