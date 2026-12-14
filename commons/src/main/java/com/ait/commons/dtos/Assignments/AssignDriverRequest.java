package com.ait.commons.dtos.Assignments;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Asignacion de conductor")
public record AssignDriverRequest(

        @Schema(description = "ID del conductor a asignar", example = "550e8400-e29b-41d4-a716-446655440000")
        @NotNull(message = "El id del conductor es requerido")
        UUID driverId
) {
}
