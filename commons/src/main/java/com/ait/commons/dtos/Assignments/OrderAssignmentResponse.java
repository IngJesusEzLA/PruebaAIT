package com.ait.commons.dtos.Assignments;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Informacion asginacion de una orden")
public record OrderAssignmentResponse(

        @Schema(description = "ID de la asignacion", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,

        @Schema(description = "ID de la orden", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID orderId,

        @Schema(description = "ID del conductor", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID driverId,

        @Schema(description = "Nombre del pdf")
        String pdfFileName,

        @Schema(description = "Nombre de imagen")
        String imageFileName,

        @Schema(description = "Fecha de creacion de la asignacion", example = "2026-12-14T01:50:54.593397Z")
        Instant createdAt,

        @Schema(description = "Fecha de actualizacion de la asginacion", example = "2026-12-18T01:50:54.593397Z")
        Instant updatedAt
) {

}


