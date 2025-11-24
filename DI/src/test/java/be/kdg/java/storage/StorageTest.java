package be.kdg.java.storage;

import be.kdg.java.TestHelper;
import be.kdg.java.exceptions.CycleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class StorageTest {
    @Test
    public void shouldThrowCycleExceptionWhenCycle() {
        try (var scan= TestHelper.scanPackage("be.kdg.java.testClasses.testCycle");) {
            assertThrows(CycleException.class, () -> new Storage(scan));
        }
    }

    @Test
    public void shouldMakeDependenciesInterface() {
        try(var scan= TestHelper.scanPackage("be.kdg.java.testClasses.interfaceDependencies")) {
            new Storage(scan);
        }
    }

    @Test
    public void shouldMakeDependenciesClass() {
        try(var scan= TestHelper.scanPackage("be.kdg.java.testClasses.lionDependecies")) {
            new Storage(scan);
        }
    }



}