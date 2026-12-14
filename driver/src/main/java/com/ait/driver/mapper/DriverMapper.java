package com.ait.driver.mapper;

import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.commons.mapper.CommonMapper;
import com.ait.driver.entity.Driver;
import org.springframework.stereotype.Component;

@Component
public class DriverMapper implements CommonMapper<DriverRequest , DriverResponse , Driver> {

    @Override
    public Driver requestAEntidad(DriverRequest request) {
        return request == null
                ? null
                : Driver.crear(
                        request.nombre(),
                        request.licenseNumber()
        );
    }

    @Override
    public DriverResponse entidadAResponse(Driver entidad) {
        String estadoTexto = Boolean.TRUE.equals(entidad.getActive()) ? "Activo" : "Inactivo";
        return entidad == null
                ? null
                : new DriverResponse(
                        entidad.getIdDriver(),
                        entidad.getName(),
                        entidad.getLicenseNumber(),
                        estadoTexto
        );
    }
}
