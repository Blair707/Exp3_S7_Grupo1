package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.dto.MascotaPatchRequest;
import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas")
public class MascotaController {

    private static final String EJEMPLO_MASCOTA = """
            {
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
            }
            """;

    private static final String EJEMPLO_MASCOTA_NO_ENCONTRADA = """
            {
              "timestamp": "2026-12-07T10:15:30",
              "status": 404,
              "error": "Not Found",
              "mensaje": "Mascota no encontrada con id 99",
              "ruta": "/api/mascotas/99"
            }
            """;

    @Autowired
    private MascotaService mascotaService;

    @Operation(
            summary = "Listar todas las mascotas",
            description = "Obtiene el listado de todas las mascotas registradas en la clínica junto a su propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de mascotas (puede venir vacío)",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Mascota.class))))
    })
    @GetMapping
    public ResponseEntity<List<Mascota>> listarMascotas() {
        return ResponseEntity.ok(mascotaService.listarMascotas());
    }

    @Operation(
            summary = "Registrar una mascota para un propietario",
            description = "Crea una nueva mascota y la asocia al usuario propietario indicado en la ruta. "
                    + "Los campos nombre y especie son obligatorios.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota registrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Mascota.class),
                            examples = @ExampleObject(name = "MascotaCreada", value = EJEMPLO_MASCOTA))),
            @ApiResponse(responseCode = "400", description = "Faltan campos obligatorios o el JSON es inválido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El propietario no existe",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<Mascota> registrarMascota(
            @Parameter(description = "ID del usuario propietario", example = "3", required = true)
            @PathVariable Long propietarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la mascota a registrar",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = MascotaRequest.class),
                            examples = @ExampleObject(name = "NuevaMascota", value = """
                                    {
                                      "nombre": "Firulais",
                                      "especie": "Perro",
                                      "raza": "Labrador",
                                      "fechaNacimiento": "2021-05-14",
                                      "sexo": "Macho"
                                    }
                                    """)))
            @RequestBody MascotaRequest request) {
        Mascota nuevaMascota = mascotaService.registrarMascota(aEntidad(request), propietarioId);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/mascotas/{id}")
                .buildAndExpand(nuevaMascota.getId())
                .toUri();
        return ResponseEntity.created(ubicacion).body(nuevaMascota);
    }

    @Operation(
            summary = "Obtener una mascota por ID",
            description = "Devuelve los datos de la mascota y de su propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Mascota.class),
                            examples = @ExampleObject(name = "Mascota", value = EJEMPLO_MASCOTA))),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese ID", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Mascota> obtenerMascotaPorId(
            @Parameter(description = "ID de la mascota", example = "1", required = true)
            @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Reemplazar los datos de una mascota",
            description = "Actualización completa: reemplaza todos los datos editables de la mascota. "
                    + "Los campos que no se envíen quedarán en null. Para cambios puntuales usar PATCH.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Mascota.class))),
            @ApiResponse(responseCode = "400", description = "Faltan campos obligatorios o el JSON es inválido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NoEncontrada", value = EJEMPLO_MASCOTA_NO_ENCONTRADA)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<Mascota> actualizarMascota(
            @Parameter(description = "ID de la mascota", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos completos de la mascota",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = MascotaRequest.class)))
            @RequestBody MascotaRequest request) {
        return ResponseEntity.ok(mascotaService.actualizarMascota(id, aEntidad(request)));
    }

    @Operation(
            summary = "Actualizar parcialmente una mascota",
            description = "Modifica solo los campos enviados en el cuerpo; los campos omitidos o en null conservan su valor actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Mascota.class))),
            @ApiResponse(responseCode = "400", description = "El JSON es inválido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NoEncontrada", value = EJEMPLO_MASCOTA_NO_ENCONTRADA)))
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Mascota> actualizarParcialMascota(
            @Parameter(description = "ID de la mascota", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Campos a modificar",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = MascotaPatchRequest.class),
                            examples = {
                                    @ExampleObject(name = "CambiarRaza", summary = "Solo cambia la raza",
                                            value = "{ \"raza\": \"Golden Retriever\" }"),
                                    @ExampleObject(name = "CambiarNombreYSexo", summary = "Cambia nombre y sexo",
                                            value = "{ \"nombre\": \"Luna\", \"sexo\": \"Hembra\" }")
                            }))
            @RequestBody MascotaPatchRequest request) {
        Mascota cambios = Mascota.builder()
                .nombre(request.nombre())
                .especie(request.especie())
                .raza(request.raza())
                .fechaNacimiento(request.fechaNacimiento())
                .sexo(request.sexo())
                .build();
        return ResponseEntity.ok(mascotaService.actualizarParcialMascota(id, cambios));
    }

    @Operation(
            summary = "Eliminar una mascota",
            description = "Elimina la mascota y, en cascada, sus citas y expedientes médicos asociados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NoEncontrada", value = EJEMPLO_MASCOTA_NO_ENCONTRADA)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(
            @Parameter(description = "ID de la mascota", example = "1", required = true)
            @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Listar mascotas de un propietario",
            description = "Obtiene todas las mascotas asociadas al usuario propietario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascotas del propietario (puede venir vacío)",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Mascota.class))))
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<List<Mascota>> listarMascotasPorPropietario(
            @Parameter(description = "ID del usuario propietario", example = "3", required = true)
            @PathVariable Long propietarioId) {
        return ResponseEntity.ok(mascotaService.listarMascotasPorPropietario(propietarioId));
    }

    private Mascota aEntidad(MascotaRequest request) {
        return Mascota.builder()
                .nombre(request.nombre())
                .especie(request.especie())
                .raza(request.raza())
                .fechaNacimiento(request.fechaNacimiento())
                .sexo(request.sexo())
                .build();
    }
}
