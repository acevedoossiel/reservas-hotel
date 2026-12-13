package com.ossiel.commons.dto.habitaciones;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de una habitación")
public record HabitacionResponse(

        @Schema(description = "Id de una habitación")
        Long id,

        @Schema(description = "Número de la habitación", example = "101")
        String numero,

        @Schema(description = "Tipo de habitación", example = "Sencilla")
        String tipo,

        @Schema(description = "Precio de la habitación", example = "1499.99")
        Double precio,

        @Schema(description = "Estado de disponibilidad de la habitación", example = "Disponible")
        String estadoHabitacion,

        @Schema(description = "Capacidad de la habitación", example = "2")
        Integer capacidad,

        @Schema(description = "Estado de registro de la habitación", example = "ACTIVO")
        String estadoRegistro
) {
}