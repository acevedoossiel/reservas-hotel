package com.ossiel.commons.enums;

import com.ossiel.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum EstadoHabitacion {
    DISPONIBLE(1L, "Disponible"),
    OCUPADA(2L, "Ocupada"),
    LIMPIEZA(3L, "Limpieza"),
    MANTENIMIENTO(4L, "Mantenimiento");

    private final Long codigo;
    private final String descripcion;

    public static EstadoHabitacion obtenerEstadoHabitacionPorCodigo(Long codigo) {
        for (EstadoHabitacion e : values()) {
            if (Objects.equals(e.codigo, codigo)) {
                return e;
            }
        }
        throw new DatoInvalidoException("Codigo de estado de habitacion no válido: " + codigo);
    }
}