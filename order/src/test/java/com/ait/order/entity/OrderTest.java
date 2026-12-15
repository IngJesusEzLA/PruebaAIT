package com.ait.order.entity;

import com.ait.commons.enums.StatusOrder;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    @Test void ordenCreadaEnStatusCreated() {
        Order order = Order.crear("CDMX", "Puebla");
        assertEquals(StatusOrder.CREATED, order.getStatus());
        assertNotNull(order.getCreatedAt());
        assertNotNull(order.getUpdatedAt());
    }
    @Test void validasTransiciones() {
        Order order = Order.crear("CDMX", "Puebla");
        order.actualizarStatus(StatusOrder.IN_TRANSIT);
        order.actualizarStatus(StatusOrder.DELIVERED);
        assertEquals(StatusOrder.DELIVERED, order.getStatus());
    }
    @Test void rechazarTransicionSegunEnum() {
        Order order = Order.crear("CDMX", "Puebla");
        assertThrows(ConflictoException.class, () -> order.actualizarStatus(StatusOrder.DELIVERED));
    }
    @Test void rechazarNuloStatus() {
        Order order = Order.crear("CDMX", "Puebla");
        assertThrows(DatoInvalidoException.class, () -> order.actualizarStatus(null));
        assertThrows(DatoInvalidoException.class, () -> Order.crear(" CDMX ", "cdmx"));
    }
}
