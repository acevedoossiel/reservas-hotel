package com.alejandro.reservas.controller;

import com.alejandro.reservas.service.ReservaService;
import com.ossiel.commons.controller.CrudController;
import com.ossiel.commons.dto.reservas.ReservaRequest;
import com.ossiel.commons.dto.reservas.ReservaResponse;
import com.ossiel.commons.enums.EstadoReserva;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ossiel.commons.docs.ProblemaDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "API Reservas", description = "Métodos para la gestión de reservas")
public class ReservaController extends CrudController<ReservaRequest, ReservaResponse, ReservaService> {

    public ReservaController(ReservaService service) {
        super(service);
    }



    @Operation(
            summary = "Actualizar estado de la reserva",
            description = "Actualiza el estado de una reserva utilizando " +
                    "el identificador de la reserva y el identificador del nuevo estado."
    )
    @ApiResponse(responseCode = "204", description = "Estado de la reserva actualizado")
    @ApiResponse(responseCode = "400", description = "Estado de reserva inválido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La reserva no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "El estado de la reserva no puede " +
            "actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idReserva}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoReserva(
            @PathVariable @Positive(message = "El idReserva debe ser positivo") Long idReserva,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado) {

        service.actualizarEstadoReserva(idReserva, idEstado);
        return ResponseEntity.noContent().build();
    }




    @Operation(
            summary = "Consultar reservas vigentes de un huésped",
            description = "Verifica si un huésped tiene reservas confirmadas o en curso."
    )
    @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente")
    @GetMapping("/internas/huesped/{idHuesped}/reservas-vigentes")
    public ResponseEntity<Boolean> tieneReservasVigentesPorHuesped(
            @PathVariable @Positive(message = "El idHuesped debe ser positivo") Long idHuesped) {

        return ResponseEntity.ok(service.tieneReservasVigentesPorHuesped(idHuesped));
    }



    @Operation(
            summary = "Consultar número de personas de una reserva vigente",
            description = "Obtiene el número de personas de la reserva confirmada " +
                    "o en curso de una habitación."
    )
    @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente")
    @GetMapping("/internas/habitacion/{idHabitacion}/numero-personas")
    public ResponseEntity<Integer> obtenerNumeroPersonasReservaVigente(
            @PathVariable @Positive(message = "El idHabitacion debe ser positivo") Long idHabitacion) {

        return ResponseEntity.ok(service.obtenerNumeroPersonasReservaVigente(idHabitacion));
    }


    @Operation(
            summary = "Obtener reporte histórico de reservas",
            description = "Obtiene todas las reservas independientemente de su estado, " +
                    "incluyendo las canceladas y eliminadas. Exclusivo para administradores."
    )
    @ApiResponse(responseCode = "200", description = "Reporte histórico obtenido correctamente")
    @ApiResponse(responseCode = "403", description = "Acceso denegado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @GetMapping("/reportes/historico")
    public ResponseEntity<List<ReservaResponse>> obtenerReporteHistorico() {

        return ResponseEntity.ok(service.obtenerReporteHistorico());
    }

    @Operation(
            summary = "Obtener reporte de reservas por estado",
            description = "Obtiene todas las reservas agrupadas por estado, " +
                    "incluyendo los registros eliminados. Exclusivo para administradores."
    )
    @ApiResponse(responseCode = "200", description = "Reporte por estado obtenido correctamente")
    @ApiResponse(responseCode = "403", description = "Acceso denegado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @GetMapping("/reportes/por-estado")
    public ResponseEntity<Map<EstadoReserva, List<ReservaResponse>>> obtenerReportePorEstado() {

        return ResponseEntity.ok(service.obtenerReportePorEstado());
    }
}