package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Mascota", description = "Mascota registrada en la clínica")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la mascota", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre de la mascota", example = "Firulais")
    private String nombre;

    @Schema(description = "Especie", example = "Perro")
    private String especie;

    @Schema(description = "Raza", example = "Labrador")
    private String raza;

    @Schema(description = "Fecha de nacimiento", example = "2021-05-14", type = "string", format = "date")
    private LocalDate fechaNacimiento;

    @Schema(description = "Sexo de la mascota", example = "Macho", allowableValues = {"Macho", "Hembra"})
    private String sexo;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Propietario de la mascota", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario propietario;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    private List<Cita> citas;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    private List<ExpedienteMedico> expedientesMedicos;
}
