package com.ait.commons.dtos.driver;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Informacion de un conductor")
public record DriverResponse(

        @Schema(description = "ID del conductor", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID idDriver,

        @Schema(description = "Nombre del conductor", example = "Jesus Ezequiel Laguna Aguilar")
        String nombre,

        @Schema(description = "Numero de licencia del conductor", example = "12345678910")
        String licenseNumber,

        @Schema(description = "Estado del conductor", example = "Activo")
        String active

) {
}
