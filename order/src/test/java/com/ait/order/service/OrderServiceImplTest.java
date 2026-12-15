package com.ait.order.service;

import com.ait.commons.enums.StatusOrder;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.order.mapper.OrderMapper;
import com.ait.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderServiceImplTest {

    private OrderRepository repository;
    private OrderServiceImpl service;

    @BeforeEach void setUp() {
        repository = mock(OrderRepository.class);
        service = new OrderServiceImpl(repository, mock(OrderMapper.class));
        when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());
    }

    @Test void permiteLimitesDeFechaIguales() {
        Instant same = Instant.parse("2026-12-01T00:00:00Z");
        assertDoesNotThrow(() -> service.buscar(StatusOrder.CREATED, same, same, null, null));
        verify(repository).findAll(any(Specification.class), any(Sort.class));
    }

    @Test void rechazaRangoDeFechasInvertido() {
        Instant from = Instant.parse("2026-12-02T00:00:00Z");
        Instant to = Instant.parse("2026-12-01T00:00:00Z");
        assertThrows(DatoInvalidoException.class,
                () -> service.buscar(null, from, to, null, null));
        verify(repository, never()).findAll(any(Specification.class), any(Sort.class));
    }

    @Test void omiteFiltrosDeTextoEnBlanco() {
        assertDoesNotThrow(() -> service.buscar(null, null, null, "  ", "\t"));
        verify(repository).findAll(any(Specification.class), any(Sort.class));
    }
}
