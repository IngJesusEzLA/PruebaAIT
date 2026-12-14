package com.ait.commons.dtos.order;

import com.ait.commons.enums.StatusOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO para manejar una orden")
public record OrderRequest(
        @Schema(description = "Origen de la orden", example = "Almacen Central CDMX")
        @NotBlank(message = "El origen es requerido")
        @Size(min = 1, max = 100, message = "El origen debe tener entre 1 y 100 caracteres")
        String origin,

        @Schema(description = "Estatus de la orden", example = "CREATED")
        @NotBlank(message = "El estatus de la orden es requerido")
        @Size(min = 1, max = 50, message = "El estatus de la orden debe tener entre 1 y 50 caracteres")
        StatusOrder status,

        @Schema(description = "Destino de la orden", example = "Sucursal Guadalajara")
        @NotBlank(message = "El destino es requierido")
        @Size(min = 1, max = 100, message = "El numero de licencia debe tener entre 1 y 50 caracteres")
        String destination

) {
}
