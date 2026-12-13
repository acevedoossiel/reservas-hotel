package com.alejandro.habitaciones.controller;

import com.alejandro.habitaciones.service.HabitacionService;
import com.ossiel.commons.controller.CrudController;
import com.ossiel.commons.docs.ProblemaDoc;
import com.ossiel.commons.dto.habitaciones.HabitacionRequest;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "API Habitaciones", description = "Metodos para la gestion de habitaciones")
public class HabitacionController extends CrudController<HabitacionRequest, HabitacionResponse, HabitacionService> {

    public HabitacionController(HabitacionService service) {
        super(service);
    }

    @GetMapping("/id-habitacion/{id}")
    @Operation(summary = "Obtener habitacion por id sin importar el estado del registro")
    @ApiResponse(responseCode = "200", description = "Habitacion encontrada")
    @ApiResponse(responseCode = "404", description = "La habitación no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HabitacionResponse> obtenerHabitacionPorIdSinEstado(
            @PathVariable @Positive(message = "El id debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerHabitacionPorIdSinEstado(id));
    }

    @PatchMapping("/{id}/estado/{idEstado}")
    @Operation(summary = "Actualizar estado de la habitacion manualmente")
    @ApiResponse(responseCode = "204", description = "Estado de la habitación actualizado")
    @ApiResponse(responseCode = "400", description = "Id de estado fuera de catálogo",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La habitación no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "El estado de la habitación no puede actualizarse",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> cambiarEstadoManual(
            @PathVariable @Positive(message = "El id de la habitación debe ser positivo") Long id,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado) {
        service.cambiarEstadoManual(id, idEstado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/internas/{idHabitacion}/estado/{idEstado}")
    @Operation(summary = "Actualizar estado de la habitacion automáticamente desde Reservas")
    @ApiResponse(responseCode = "204", description = "Estado de la habitación actualizado")
    @ApiResponse(responseCode = "404", description = "La habitación no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> cambiarEstadoAutomatico(
            @PathVariable @Positive(message = "El idHabitacion debe ser positivo") Long idHabitacion,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado) {
        service.cambiarEstadoAutomatico(idHabitacion, idEstado);
        return ResponseEntity.noContent().build();
    }
}