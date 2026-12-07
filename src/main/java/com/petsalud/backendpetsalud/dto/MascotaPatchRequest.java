package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "MascotaPatchRequest", description = "Campos opcionales para actualizar parcialmente una mascota. Solo se modifican los campos enviados.")
public record MascotaPatchRequest(
        @Schema(description = "Nuevo nombre", example = "Firulais Jr.")
        String nombre,
        @Schema(description = "Nueva especie", example = "Perro")
        String especie,
        @Schema(description = "Nueva raza", example = "Golden Retriever")
        String raza,
        @Schema(description = "Nueva fecha de nacimiento (yyyy-MM-dd)", example = "2021-05-14", type = "string", format = "date")
        LocalDate fechaNacimiento,
        @Schema(description = "Nuevo sexo", example = "Macho", allowableValues = {"Macho", "Hembra"})
        String sexo
) {
}
