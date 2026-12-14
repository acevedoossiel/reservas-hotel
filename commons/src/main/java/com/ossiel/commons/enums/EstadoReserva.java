package com.ossiel.commons.enums;

import com.ossiel.commons.exceptions.DatoInvalidoException;
import com.ossiel.commons.utils.ValoresNumericosUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public enum EstadoReserva {

    CONFIRMADA(1L, "Reserva creada", true, false, true) {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return EnumSet.of(EN_CURSO, CANCELADA);
        }
    },

    EN_CURSO(2L, "Check-in realizado", true, false, false) {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return EnumSet.of(FINALIZADA);
        }
    },

    FINALIZADA(3L, "Check-out realizado", false, true, false) {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return Set.of();
        }
    },

    CANCELADA(4L, "Reserva cancelada", false, true, false) {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return Set.of();
        }
    };

    private final Long codigo;

    private final String descripcion;

    private final boolean actualizable;

    private final boolean eliminable;

    private final boolean fechaEntradaModificable;

    public abstract Set<EstadoReserva> puedeCambiar();

    public boolean puedeCambiarA(EstadoReserva estadoReserva) {
        return estadoReserva != null && puedeCambiar().contains(estadoReserva);
    }

    public static EstadoReserva obtenerEstadoReservaPorCodigo(Long codigo) {

        ValoresNumericosUtils.validarLongPositivo(codigo,
                "El código es requerido y debe ser positivo");

        for (EstadoReserva e : values()) {
            if (Objects.equals(e.codigo, codigo)) {
                return e;
            }
        }

        throw new DatoInvalidoException(
                "Código de estado de reserva no válido: " + codigo);
    }


    public static Set<EstadoReserva> obtenerEstadosVigentes() {
        return EnumSet.of(CONFIRMADA, EN_CURSO);
    }
}