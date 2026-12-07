package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "MascotaRequest", description = "Datos completos para registrar o reemplazar una mascota")
public record MascotaRequest(
        @Schema(description = "Nombre de la mascota", example = "Firulais", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,
        @Schema(description = "Especie", example = "Perro", requiredMode = Schema.RequiredMode.REQUIRED)
        String especie,
        @Schema(description = "Raza", example = "Labrador")
        String raza,
        @Schema(description = "Fecha de nacimiento (yyyy-MM-dd)", example = "2021-05-14", type = "string", format = "date")
        LocalDate fechaNacimiento,
        @Schema(description = "Sexo de la mascota", example = "Macho", allowableValues = {"Macho", "Hembra"})
        String sexo
) {
}
