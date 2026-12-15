package com.ait.order.service;

import com.ait.commons.clients.DriverClient;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.commons.enums.StatusOrder;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.order.entity.Order;
import com.ait.order.entity.OrderAssignment;
import com.ait.order.repository.OrderAssignmentRepository;
import com.ait.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderAssignmentImplTest {

    private OrderRepository orders;
    private OrderAssignmentRepository assignments;
    private DriverClient drivers;
    private OrderAssignmentServiceImpl service;
    private UUID orderId;
    private UUID driverId;

    @BeforeEach void setUp() {
        orders = mock(OrderRepository.class);
        assignments = mock(OrderAssignmentRepository.class);
        drivers = mock(DriverClient.class);
        service = new OrderAssignmentServiceImpl(orders, assignments, drivers);
        orderId = UUID.randomUUID();
        driverId = UUID.randomUUID();
        when(assignments.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(assignments.saveAndFlush(any(OrderAssignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test void asignaConductorActivoAOrdenCreada() {
        when(orders.findById(orderId)).thenReturn(Optional.of(Order.crear("CDMX", "Puebla")));
        when(drivers.obtenerPorId(driverId)).thenReturn(new DriverResponse(driverId, "Ana", "LIC-1", true));
        var response = service.asignar(orderId, driverId);
        assertEquals(orderId, response.orderId());
        assertEquals(driverId, response.driverId());
        verify(assignments).saveAndFlush(any(OrderAssignment.class));
    }

    @Test void rechazaConductorInactivoSinGuardarAsignacion() {
        when(orders.findById(orderId)).thenReturn(Optional.of(Order.crear("CDMX", "Puebla")));
        when(drivers.obtenerPorId(driverId)).thenReturn(new DriverResponse(driverId, "Ana", "LIC-1", false));
        assertThrows(ConflictoException.class, () -> service.asignar(orderId, driverId));
        verify(assignments, never()).saveAndFlush(any(OrderAssignment.class));
    }

    @Test void rechazaAsignacionSiLaOrdenNoEstaCreada() {
        Order order = Order.crear("CDMX", "Puebla");
        order.actualizarStatus(StatusOrder.IN_TRANSIT);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        assertThrows(ConflictoException.class, () -> service.asignar(orderId, driverId));
        verifyNoInteractions(drivers);
    }

    @Test void guardaPdfConFirmaYExtensionValidas() {
        OrderAssignment assignment = OrderAssignment.crear(orderId, driverId);
        when(assignments.findByOrderId(orderId)).thenReturn(Optional.of(assignment));
        byte[] pdf = "%PDF-1.7 sample".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile("file", "guide.pdf", "application/pdf", pdf);
        var response = service.subir(orderId, file, true);
        assertEquals("guide.pdf", response.pdfFileName());
        verify(assignments).saveAndFlush(assignment);
    }

    @Test void rechazaPdfFalso() {
        OrderAssignment assignment = OrderAssignment.crear(orderId, driverId);
        when(assignments.findByOrderId(orderId)).thenReturn(Optional.of(assignment));
        MockMultipartFile file = new MockMultipartFile("file", "guide.pdf", "application/pdf", "not a pdf".getBytes());
        assertThrows(DatoInvalidoException.class, () -> service.subir(orderId, file, true));
        verify(assignments, never()).saveAndFlush(any(OrderAssignment.class));
    }

}
