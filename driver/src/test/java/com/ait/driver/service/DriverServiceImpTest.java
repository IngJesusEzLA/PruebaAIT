package com.ait.driver.service;

import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.driver.entity.Driver;
import com.ait.driver.mapper.DriverMapper;
import com.ait.driver.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DriverServiceImpTest {
    private DriverRepository repository;
    private DriverMapper mapper;
    private DriverServiceImp service;

    @BeforeEach
    void setUp() {
        repository = mock(DriverRepository.class);
        mapper = mock(DriverMapper.class);
        service = new DriverServiceImp(repository, mapper);
    }

    @Test void createDriverActive() {
        DriverRequest request = new DriverRequest("Ana Pérez", "LIC-001");
        Driver entity = Driver.crear(request.nombre(), request.licenseNumber());
        DriverResponse response = new DriverResponse(UUID.randomUUID(), "Ana Pérez", "LIC-001", true);
        when(repository.existsByLicenseNumber("LIC-001")).thenReturn(false);
        when(mapper.requestAEntidad(request)).thenReturn(entity);
        when(repository.saveAndFlush(entity)).thenReturn(entity);
        when(mapper.entidadAResponse(entity)).thenReturn(response);

        assertTrue(service.create(request).active());
        verify(repository).saveAndFlush(entity);
    }

    @Test void rechazarLicenseDuplicada() {
        DriverRequest request = new DriverRequest("Ana Pérez", "LIC-001");
        when(repository.existsByLicenseNumber("LIC-001")).thenReturn(true);
        assertThrows(ConflictoException.class, () -> service.create(request));
        verify(repository, never()).saveAndFlush(any(Driver.class));
    }

    @Test void listarActivos() {
        Driver active = Driver.crear("Ana", "LIC-1");
        DriverResponse response = new DriverResponse(UUID.randomUUID(), "Ana", "LIC-1", true);
        when(repository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(active));
        when(mapper.entidadAResponse(active)).thenReturn(response);
        assertEquals(List.of(response), service.listaActive());
    }
}
