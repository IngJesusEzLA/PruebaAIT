package com.ait.driver.service;

import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.RecursoNoEncontradoException;
import com.ait.driver.entity.Driver;
import com.ait.driver.mapper.DriverMapper;
import com.ait.driver.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DriverServiceImp implements DriverService{

    private final DriverRepository driverRepository;

    private final DriverMapper driverMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> listaActive() {
       log.info("Listando conductores activos ");

       return driverRepository.findByActiveTrueOrderByNameAsc()
               .stream()
               .map(driverMapper::entidadAResponse)
               .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse listaPorID(UUID id) {
        log.info("Buscando conductor por UUID: {}", id);

        return driverMapper.entidadAResponse(
                driverRepository.findById(id)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException("Conductor no encontrado con UUID : " + id))
        );
    }

    @Override
    public DriverResponse create(DriverRequest request) {
        log.info("Registrando nuevo conductor: {}", request.nombre());

        validarLicenciaUnica(request);

        Driver driver = driverMapper.requestAEntidad(request);

        driverRepository.saveAndFlush(driver);

        log.info("Conductor registrado UUID={}", driver.getIdDriver());

        return driverMapper.entidadAResponse(driver);
    }

    private void validarLicenciaUnica(DriverRequest request){
        log.info("Obteniendo licencis unica");

        if(driverRepository.existsByLicenseNumber(
                request.licenseNumber().trim()))
            throw new ConflictoException(
                    "Ya existe un conductor con la licencia: " + request.licenseNumber()
            );
    }
}
