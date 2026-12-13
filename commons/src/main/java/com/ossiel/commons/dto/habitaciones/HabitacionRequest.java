package com.ossiel.commons.dto.habitaciones;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para crear o actualizar una habitación")
public record HabitacionRequest(

        @Schema(description = "Número de la habitación", example = "101")
        @NotBlank(message = "El número de habitación es obligatorio")
        @Pattern(regexp = "^[1-9][0-9]*$", message = "El número de habitación debe ser un entero mayor a 0")
        @Size(max = 10, message = "El número de habitación no puede exceder los 10 caracteres")
        String numero,

        @Schema(description = "Id del tipo de habitación (1: Sencilla, 2: Doble, 3: Suite)", example = "1")
        @NotNull(message = "El tipo de habitación es obligatorio")
        @Positive(message = "El id del tipo de habitación debe ser positivo")
        Long idTipo,

        @Schema(description = "Precio de la habitación", example = "1499.99")
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio debe tener máximo 8 enteros y 2 decimales")
        Double precio,

        @Schema(description = "Capacidad de la habitación", example = "2")
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad mínima debe ser 1")
        Integer capacidad
) {
}