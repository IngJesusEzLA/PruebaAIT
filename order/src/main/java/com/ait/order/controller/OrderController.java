package com.ait.order.controller;

import com.ait.commons.docs.ProblemaDocs;
import com.ait.commons.dtos.order.OrderRequest;
import com.ait.commons.dtos.order.OrderResponse;
import com.ait.commons.enums.StatusOrder;
import com.ait.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Tag(name = "API Order", description = "Métodos para la gestión de órdenes")
@ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDocs.class)))
@ApiResponse(responseCode = "500", description = "Error interno del servidor",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDocs.class)))
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Crear una orden",
            description = "La orden nace en estado CREATED.")
    @ApiResponse(responseCode = "201", description = "Orden creada")
    @PostMapping
    public ResponseEntity<OrderResponse> registrar(
            @Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(request));
    }

    @Operation(summary = "Consultar una orden por ID")
    @ApiResponse(responseCode = "200", description = "Orden encontrada")
    @ApiResponse(responseCode = "404", description = "La orden no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDocs.class)))
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> obtenerPorId(
            @Parameter(description = "UUID de la orden")
            @PathVariable UUID id) {
        return ResponseEntity.ok(orderService.obtenerPorId(id));
    }

    @Operation(summary = "Cambiar el estado de una orden",
            description = "StatusOrder determina las transiciones permitidas.")
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> actualizarStatus(
            @PathVariable UUID id,
            @Parameter(description = "Nuevo estado válido", example = "IN_TRANSIT")
            @RequestParam StatusOrder status) {
        return ResponseEntity.ok(orderService.actualizarStatus(id, status));
    }

    @Operation(summary = "Buscar órdenes con filtros dinámicos",
            description = "Todos los filtros son opcionales y se combinan.")
    @GetMapping("/buscar")
    public ResponseEntity<List<OrderResponse>> buscar(
            @Parameter(description = "Estado de la orden")
            @RequestParam(required = false) StatusOrder status,

            @Parameter(description = "Creadas desde, ISO-8601",
                    example = "2026-12-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Creadas hasta; límite exclusivo, ISO-8601",
                    example = "2026-12-31T23:59:59Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,

            @Parameter(description = "Texto contenido en el origen", example = "mex")
            @RequestParam(required = false) String origin,

            @Parameter(description = "Texto contenido en el destino", example = "guada")
            @RequestParam(required = false) String destination) {
        return ResponseEntity.ok(orderService.buscar(status, from, to, origin, destination));
    }
}