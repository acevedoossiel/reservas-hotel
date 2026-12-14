package com.alejandro.reservas.entity;

import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.EstadoReserva;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.DatoInvalidoException;
import com.ossiel.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "RESERVAS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RESERVA")
    private Long id;

    @Column(name = "ID_HUESPED", nullable = false)
    private Long idHuesped;

    @Column(name = "ID_HABITACION", nullable = false)
    private Long idHabitacion;

    @Column(name = "FECHA_ENTRADA", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "FECHA_SALIDA", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "NUMERO_PERSONAS", nullable = false)
    private Integer numeroPersonas;

    @Column(name = "PRECIO_NOCHE")
    private Double precioNoche;

    @Column(name = "PRECIO_TOTAL")
    private Double precioTotal;

    @Column(name = "ESTADO", length = 20)
    @Enumerated(EnumType.STRING)
    private EstadoReserva estadoReserva;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", length = 20)
    private EstadoRegistro estadoRegistro;



    private static void validarDatos(Long idHuesped, Long idHabitacion,
                                     Integer numeroPersonas, Double precioNoche) {

        ValoresNumericosUtils.validarLongPositivo(idHuesped,
                "El id del huésped debe ser positivo");

        ValoresNumericosUtils.validarLongPositivo(idHabitacion,
                "El id de la habitación debe ser positivo");

        ValoresNumericosUtils.validarEnteroPositivo(numeroPersonas,
                "El número mínimo de personas debe ser 1");

        ValoresNumericosUtils.validarNumeroRequerido(precioNoche,
                "El precio por noche es obligatorio");

        if (precioNoche <= 0)
            throw new DatoInvalidoException(
                    "El precio por noche debe ser mayor a 0");
    }


    private static void validarFechas(LocalDate fechaEntrada, LocalDate fechaSalida) {

        if (fechaEntrada == null)
            throw new DatoInvalidoException(
                    "La fecha de entrada es obligatoria");

        if (fechaSalida == null)
            throw new DatoInvalidoException(
                    "La fecha de salida es obligatoria");

        if (!fechaEntrada.isBefore(fechaSalida))
            throw new DatoInvalidoException(
                    "La fecha de entrada debe ser anterior a la fecha de salida");
    }


    private static Double calcularPrecioTotal(LocalDate fechaEntrada,
                                              LocalDate fechaSalida,
                                              Double precioNoche) {

        long numeroNoches = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);

        return BigDecimal.valueOf(precioNoche)
                .multiply(BigDecimal.valueOf(numeroNoches))
                .doubleValue();
    }

    public void eliminar() {

        validarEliminacionPermitida();

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }


    public static Reserva crear(Long idHuesped, Long idHabitacion,
                                LocalDate fechaEntrada, LocalDate fechaSalida,
                                Integer numeroPersonas, Double precioNoche) {

        validarDatos(idHuesped, idHabitacion, numeroPersonas, precioNoche);

        validarFechas(fechaEntrada, fechaSalida);

        Double precioTotal = calcularPrecioTotal(
                fechaEntrada, fechaSalida, precioNoche);

        return Reserva.builder()
                .idHuesped(idHuesped)
                .idHabitacion(idHabitacion)
                .fechaEntrada(fechaEntrada)
                .fechaSalida(fechaSalida)
                .numeroPersonas(numeroPersonas)
                .precioNoche(precioNoche)
                .precioTotal(precioTotal)
                .estadoReserva(EstadoReserva.CONFIRMADA)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }


    public void actualizar(
            Long idHuesped, Long idHabitacion,
            LocalDate fechaEntrada, LocalDate fechaSalida,
            Integer numeroPersonas) {

        validarActualizacionPermitida();

        validarDatosInmutables(idHuesped, idHabitacion, numeroPersonas);

        if (!estadoReserva.isFechaEntradaModificable() &&
                !Objects.equals(this.fechaEntrada, fechaEntrada))
            throw new ConflictoException(
                    "No se puede modificar la fecha de entrada después del check-in");

        validarFechas(fechaEntrada, fechaSalida);

        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;

        this.precioTotal = calcularPrecioTotal(
                fechaEntrada, fechaSalida, this.precioNoche);
    }

    public void actualizarEstadoReserva(EstadoReserva nuevoEstado) {

        validarActualizacionPermitida();

        if (nuevoEstado == null)
            throw new DatoInvalidoException(
                    "El nuevo estado de la reserva es requerido");

        if (!estadoReserva.puedeCambiarA(nuevoEstado))
            throw new ConflictoException(
                    "La reserva con estado " + estadoReserva +
                            " solo puede cambiar a: " +
                            estadoReserva.puedeCambiar());

        this.estadoReserva = nuevoEstado;
    }



    private void validarNoEliminada() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("La reserva ya está eliminada");
    }

    private void validarActualizacionPermitida() {

        validarNoEliminada();

        if (!estadoReserva.isActualizable())
            throw new ConflictoException(
                    "La reserva con estado " + estadoReserva +
                            " no puede actualizarse");
    }

    private void validarEliminacionPermitida() {

        validarNoEliminada();

        if (!estadoReserva.isEliminable())
            throw new ConflictoException(
                    "La reserva con estado " + estadoReserva +
                            " no puede eliminarse");
    }


    private void validarDatosInmutables(
            Long idHuesped, Long idHabitacion, Integer numeroPersonas) {

        if (!Objects.equals(this.idHuesped, idHuesped))
            throw new ConflictoException(
                    "No se puede cambiar el huésped de una reserva");

        if (!Objects.equals(this.idHabitacion, idHabitacion))
            throw new ConflictoException(
                    "No se puede cambiar la habitación de una reserva");

        if (!Objects.equals(this.numeroPersonas, numeroPersonas))
            throw new ConflictoException(
                    "No se puede cambiar el número de personas de una reserva");
    }


}