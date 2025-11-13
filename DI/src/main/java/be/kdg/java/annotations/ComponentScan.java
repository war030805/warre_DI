package be.kdg.java.annotations;

@Component
public @interface ComponentScan {
    String value() default "";
}
