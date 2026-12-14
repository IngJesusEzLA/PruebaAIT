package com.ait.commons.dtos.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "DTO para manejar un conductor")
public record DriverRequest(
        @Schema(description = "Nombre del conductor", example = "Jesus Ezequiel Laguna Aguilar")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 100, message = "El nombre debe tener entre 1 y 100 caracteres")
        String nombre,

        @Schema(description = "Numero de licencia del conductor", example = "12345678910")
        @NotBlank(message = "El numero de licencia es requerido")
        @Size(min = 1, max = 50, message = "El numero de licencia debe tener entre 1 y 50 caracteres")
        String licenseNumber
        ) {
}
