package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "ErrorResponse", description = "Estructura estándar de error devuelta por la API")
public record ErrorResponse(
        @Schema(description = "Fecha y hora del error", example = "2026-12-07T10:15:30")
        LocalDateTime timestamp,
        @Schema(description = "Código HTTP", example = "404")
        int status,
        @Schema(description = "Descripción corta del código HTTP", example = "Not Found")
        String error,
        @Schema(description = "Detalle del problema", example = "Mascota no encontrada con id 99")
        String mensaje,
        @Schema(description = "Ruta solicitada", example = "/api/mascotas/99")
        String ruta
) {
}
