package be.kdg.java.test.annotations;


import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.test.FullAutoWarredTestExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
@ExtendWith(FullAutoWarredTestExtension.class)
public @interface FullAutoWarredTest {
}
