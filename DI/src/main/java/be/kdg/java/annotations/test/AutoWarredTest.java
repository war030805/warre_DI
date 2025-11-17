package be.kdg.java.annotations.test;

import be.kdg.java.annotations.Component;
import be.kdg.java.test.AutoWarredTestExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@ExtendWith(AutoWarredTestExtension.class)
public @interface AutoWarredTest {
}
