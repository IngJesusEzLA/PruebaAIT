package com.ait.driver.service;

import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;

import java.util.List;
import java.util.UUID;

public interface DriverService{

    List<DriverResponse> listaActive();

    DriverResponse listaPorID(UUID id);

    DriverResponse create(DriverRequest request);

}
