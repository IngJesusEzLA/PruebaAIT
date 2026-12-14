package com.ait.commons.clients;

import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "driver", path = "/api/driver")
public interface DriverClient {

    @GetMapping("/{id}")
    DriverResponse obtenerPorId(@PathVariable("id") UUID id);
}
