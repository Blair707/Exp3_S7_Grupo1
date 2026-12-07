package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas")
public class CitaController {

    private static final String EJEMPLO_CITA = """
            {
              "id": 1,
              "fechaHora": "2026-12-10T10:30:00",
              "estado": "Agendada",
              "motivo": "Control anual y vacuna antirrábica",
              "mascota": {
                "id": 1,
                "nombre": "Firulais",
                "especie": "Perro",
                "raza": "Labrador",
                "fechaNacimiento": "2021-05-14",
                "sexo": "Macho",
                "propietario": {
                  "id": 3,
                  "email": "cliente@petsalud.cl",
                  "nombre": "Camila",
                  "apellido": "Rojas",
                  "telefono": "+56912345678",
                  "direccion": "Av. Providencia 1234, Santiago",
                  "rol": "CLIENTE"
                }
              },
              "veterinario": {
                "id": 2,
                "email": "veterinario@petsalud.cl",
                "nombre": "Matías",
                "apellido": "González",
                "telefono": "+56987654321",
                "direccion": "Clínica PetSalud, Santiago",
                "rol": "VETERINARIO"
              }
            }
            """;

    @Autowired
    private CitaService citaService;

    @Operation(
            summary = "Listar todas las citas",
            description = "Obtiene el listado completo de citas registradas en la clínica, sin importar su estado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas (puede venir vacío)",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Cita.class))))
    })
    @GetMapping
    public ResponseEntity<List<Cita>> listarCitas() {
        return ResponseEntity.ok(citaService.listarCitas());
    }

    @Operation(
            summary = "Agendar una nueva cita",
            description = "Crea una cita para una mascota con un veterinario en la fecha y hora indicadas. "
                    + "La cita se crea siempre con estado 'Agendada'. El usuario indicado en veterinarioId debe tener rol VETERINARIO.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita creada correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Cita.class),
                            examples = @ExampleObject(name = "CitaCreada", value = EJEMPLO_CITA))),
            @ApiResponse(responseCode = "400", description = "Parámetros faltantes, fecha con formato inválido o el usuario no es veterinario",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La mascota o el veterinario no existen",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description = "ID de la mascota que asistirá", example = "1", required = true)
            @RequestParam Long mascotaId,
            @Parameter(description = "ID del usuario veterinario que atenderá", example = "2", required = true)
            @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora de la cita en formato ISO 8601 (yyyy-MM-ddTHH:mm:ss)",
                    example = "2026-12-10T10:30:00", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHora,
            @Parameter(description = "Motivo de la consulta", example = "Control anual y vacuna antirrábica", required = true)
            @RequestParam String motivo) {
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHora, motivo);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .replaceQuery(null)
                .path("/{id}")
                .buildAndExpand(nuevaCita.getId())
                .toUri();
        return ResponseEntity.created(ubicacion).body(nuevaCita);
    }

    @Operation(
            summary = "Obtener una cita por ID",
            description = "Devuelve el detalle de una cita, incluyendo la mascota y el veterinario asignado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Cita.class),
                            examples = @ExampleObject(name = "Cita", value = EJEMPLO_CITA))),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese ID", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cita> obtenerCitaPorId(
            @Parameter(description = "ID de la cita", example = "1", required = true)
            @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Actualizar el estado de una cita",
            description = "Cambia el estado de una cita existente. Valores permitidos: Agendada, Confirmada, Completada, Cancelada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Cita.class))),
            @ApiResponse(responseCode = "400", description = "Estado no permitido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "EstadoInvalido", value = """
                                    {
                                      "timestamp": "2026-12-07T10:15:30",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "mensaje": "Estado inválido: Pendiente. Valores permitidos: [Agendada, Confirmada, Completada, Cancelada]",
                                      "ruta": "/api/citas/1/estado"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<Cita> actualizarEstadoCita(
            @Parameter(description = "ID de la cita", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita", example = "Confirmada", required = true,
                    schema = @Schema(type = "string", allowableValues = {"Agendada", "Confirmada", "Completada", "Cancelada"}))
            @RequestParam String estado) {
        return ResponseEntity.ok(citaService.actualizarEstadoCita(id, estado));
    }

    @Operation(
            summary = "Cancelar (eliminar) una cita",
            description = "Elimina definitivamente la cita indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita eliminada", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(
            @Parameter(description = "ID de la cita", example = "1", required = true)
            @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Listar citas de una mascota",
            description = "Obtiene todas las citas asociadas a la mascota indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas de la mascota (puede venir vacío)",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Cita.class))))
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<List<Cita>> listarCitasPorMascota(
            @Parameter(description = "ID de la mascota", example = "1", required = true)
            @PathVariable Long mascotaId) {
        return ResponseEntity.ok(citaService.listarCitasPorMascota(mascotaId));
    }

    @Operation(
            summary = "Listar citas de un veterinario",
            description = "Obtiene la agenda de citas asignadas al veterinario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas del veterinario (puede venir vacío)",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Cita.class))))
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(
            @Parameter(description = "ID del veterinario", example = "2", required = true)
            @PathVariable Long veterinarioId) {
        return ResponseEntity.ok(citaService.listarCitasPorVeterinario(veterinarioId));
    }

    @Operation(
            summary = "Listar citas entre dos fechas",
            description = "Obtiene las citas cuya fecha y hora se encuentran dentro del rango indicado (ambos extremos incluidos).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas dentro del rango",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Cita.class)))),
            @ApiResponse(responseCode = "400", description = "Fechas con formato inválido o inicio posterior al fin",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango (ISO 8601)", example = "2026-12-01T00:00:00", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(description = "Fin del rango (ISO 8601)", example = "2026-12-31T23:59:59", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(citaService.listarCitasEntreFechas(inicio, fin));
    }
}
