package com.ait.driver.controller;

import com.ait.commons.docs.ProblemaDocs;
import com.ait.commons.dtos.driver.DriverRequest;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.driver.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/driver")
@RequiredArgsConstructor
@Tag(name = "API Driver", description = "Métodos para la gestión de drivers")

@ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDocs.class)))
@ApiResponse(responseCode = "500", description = "Error interno del servidor",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDocs.class)))
public class DriverController {

    private final DriverService driverService;

    @GetMapping
    @Operation(summary = "Listar conductores activos", description = "Todos los filtros son opcionales")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    public ResponseEntity<List<DriverResponse>> listar(){
        return ResponseEntity.ok(driverService.listaActive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Conductores por ID", description = "Busqueda de conductor por ID")
    @ApiResponse(responseCode = "200", description = "Conductor encontrado")
    @ApiResponse(responseCode = "404", description = "El conductor no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDocs.class)))
    public ResponseEntity<DriverResponse> listaPorID(

            @Parameter(description = "UUID del conductor", example = "1")
            @PathVariable @NotNull(message = "El UUID debe ser psoitivo") UUID id

    ){
        return ResponseEntity.ok(driverService.listaPorID(id));
    }

    @PostMapping
    @Operation(summary = "Agregar conductor", description = "Agregar conductor en la DB")
    @ApiResponse(responseCode = "201", description = "Resgistro exitoso")
    @ApiResponse(responseCode = "409", description = "Conflicto con datos existentes",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDocs.class)))
    public ResponseEntity<DriverResponse> registrar(

            @Valid @RequestBody DriverRequest request

    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(driverService.create(request));

    }

}
