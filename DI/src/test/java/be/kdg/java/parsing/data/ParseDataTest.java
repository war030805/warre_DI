package be.kdg.java.parsing.data;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class ParseDataTest {

    @Test
    void ShouldReturnStringForParseStringToInt() {
        var number= ParseData.parseStringToObject("1");
        Assertions.assertEquals(Integer.class, number.getClass());
    }

    @Test
    void ShouldReturnStringForParseStringToLong() {
        var number= ParseData.parseStringToObject(String.valueOf(Long.MAX_VALUE));
        Assertions.assertEquals(Long.class, number.getClass());
    }

    @Test
    void ShouldReturnStringForParseStringToDouble() {
        var string= ParseData.parseStringToObject(String.valueOf(Double.MAX_VALUE));
        Assertions.assertEquals(Double.class, string.getClass());
    }
    @Test
    void ShouldReturnStringForParseStringToUUID() {
        var string= ParseData.parseStringToObject(String.valueOf(UUID.randomUUID()));
        Assertions.assertEquals(UUID.class, string.getClass());
    }

    @Test
    void ShouldReturnStringForParseStringToString() {
        var string= ParseData.parseStringToObject("string");
        Assertions.assertEquals(String.class, string.getClass());
    }


}