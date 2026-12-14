package com.ait.commons.dtos.order;

import com.ait.commons.enums.StatusOrder;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Informacion de la orden")
public record OrderResponse(

        @Schema(description = "ID de la orden", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID idOrden,

        @Schema(description = "Origen de la orden", example = "Almacen CDXM")
        String origin,

        @Schema(description = "Status de la orden", example = "CREATED")
        StatusOrder status,

        @Schema(description = "Destino de la orden", example = "Almacen guadalajara")
        String destination,

        @Schema(description = "Fecha de creacion de la orden", example = "2026-12-13T01:50:54.593397Z")
        Instant createdAt,

        @Schema(description = "Fecha de actualizacion de la orden", example = "2026-12-24T01:50:54.593397Z")
        Instant updatedAt

) {
}
