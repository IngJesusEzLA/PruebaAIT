package com.ait.commons.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StatusOrderTest {
    @Test void cambioStatusCambioPermitido() {
        assertTrue(StatusOrder.CREATED.puedeCambiar(StatusOrder.IN_TRANSIT));
        assertTrue(StatusOrder.CREATED.puedeCambiar(StatusOrder.CANCELLED));
        assertFalse(StatusOrder.CREATED.puedeCambiar(StatusOrder.DELIVERED));
    }
    @Test void statusTerminalCambioNoValido() {
        assertTrue(StatusOrder.DELIVERED.puedeCambiar().isEmpty());
        assertTrue(StatusOrder.CANCELLED.puedeCambiar().isEmpty());
    }

}
