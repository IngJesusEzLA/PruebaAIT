package com.ait.driver.entity;

import com.ait.commons.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DriverTest {

    @Test
    void newDriverActive() {
        Driver driver = Driver.crear(" Ana Pérez ", " LIC-001 ");
        assertTrue(driver.getActive());
        assertEquals("Ana Pérez", driver.getName());
        assertEquals("LIC-001", driver.getLicenseNumber());
    }
    @Test void noAceptarBlank() {
        assertThrows(DatoInvalidoException.class, () -> Driver.crear("Ana Pérez", "  "));
    }
}
