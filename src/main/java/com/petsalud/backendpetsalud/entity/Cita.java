package com.petsalud.backendpetsalud.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Cita", description = "Cita veterinaria agendada para una mascota con un veterinario")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la cita", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha y hora de la cita (ISO 8601)", example = "2026-12-10T10:30:00")
    private LocalDateTime fechaHora;

    @Schema(description = "Estado actual de la cita", example = "Agendada",
            allowableValues = {"Agendada", "Confirmada", "Completada", "Cancelada"})
    private String estado;

    @Schema(description = "Motivo de la consulta", example = "Control anual y vacuna antirrábica")
    private String motivo;

    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @Schema(description = "Mascota que asiste a la cita")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @Schema(description = "Veterinario que atiende la cita")
    private Usuario veterinario;
}
