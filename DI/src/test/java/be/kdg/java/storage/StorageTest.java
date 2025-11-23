package be.kdg.java.storage;

import be.kdg.java.TestHelper;
import be.kdg.java.exceptions.CycleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageTest {
    @Test
    public void shouldThrowCycleExceptionWhenCycle() {
        var scan= TestHelper.scanPackage("be.kdg.java.testCycl");

        assertThrows(CycleException.class, () -> new Storage(scan));

        scan.close();
    }



}