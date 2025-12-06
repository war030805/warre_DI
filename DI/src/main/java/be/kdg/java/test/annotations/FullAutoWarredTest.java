package be.kdg.java.test.annotations;


import be.kdg.java.dependency.annotations.Component;
import be.kdg.java.test.FullAutoWarredTestExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@ExtendWith(FullAutoWarredTestExtension.class)
public @interface FullAutoWarredTest {
}
