package com.ossiel.commons.dto.reservas;

import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.enums.EstadoRegistro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Información de una reserva")
public record ReservaResponse(

        @Schema(description = "Identificador único de la reserva", example = "1")
        Long id,

        @Schema(description = "Información del huésped")
        HuespedResponse huesped,

        @Schema(description = "Información de la habitación")
        HabitacionResponse habitacion,

        @Schema(description = "Fecha de entrada", example = "2026-12-15")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", example = "2026-12-20")
        LocalDate fechaSalida,

        @Schema(description = "Número de personas", example = "2")
        Integer numeroPersonas,

        @Schema(description = "Precio por noche", example = "1500.00")
        Double precioNoche,

        @Schema(description = "Precio total de la reserva", example = "7500.00")
        Double precioTotal,

        @Schema(description = "Identificador del estado de la reserva", example = "1")
        Long idEstado,

        @Schema(description = "Estado de la reserva", example = "CONFIRMADA")
        String estado,

        @Schema(description = "Estado de registro de la reserva", example = "ACTIVO")
        EstadoRegistro estadoRegistro
) {
}