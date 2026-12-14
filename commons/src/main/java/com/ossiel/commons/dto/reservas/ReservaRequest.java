package com.ossiel.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Datos necesarios para crear o actualizar una reserva")
public record ReservaRequest(

        @Schema(description = "Id del huésped", example = "1")
        @NotNull(message = "El huésped es obligatorio")
        @Positive(message = "El id del huésped debe ser positivo")
        Long idHuesped,

        @Schema(description = "Id de la habitación", example = "1")
        @NotNull(message = "La habitación es obligatoria")
        @Positive(message = "El id de la habitación debe ser positivo")
        Long idHabitacion,

        @Schema(description = "Fecha de entrada", example = "2026-12-15")
        @NotNull(message = "La fecha de entrada es obligatoria")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", example = "2026-12-20")
        @NotNull(message = "La fecha de salida es obligatoria")
        LocalDate fechaSalida,

        @Schema(description = "Número de personas", example = "2")
        @NotNull(message = "El número de personas es obligatorio")
        @Min(value = 1, message = "El número mínimo de personas debe ser 1")
        Integer numeroPersonas
) {
}