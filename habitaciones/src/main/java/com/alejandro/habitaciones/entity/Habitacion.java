package com.alejandro.habitaciones.entity;

import com.ossiel.commons.enums.EstadoHabitacion;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.TipoHabitacion;
import com.ossiel.commons.exceptions.DatoInvalidoException;
import com.ossiel.commons.utils.StringCustomUtils;
import com.ossiel.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "HABITACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HABITACION")
    private Long id;

    @Column(name = "NUMERO", nullable = false)
    private String numero;

    @Column(name = "TIPO", nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoHabitacion tipoHabitacion;

    @Column(name = "PRECIO", nullable = false)
    private Double precio;

    @Column(name = "CAPACIDAD", nullable = false)
    private Integer capacidad;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "ESTADO_HABITACION", nullable = false)
    private EstadoHabitacion estadoHabitacion = EstadoHabitacion.DISPONIBLE;

    @Column(name = "ESTADO_REGISTRO", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoRegistro estadoRegistro;

    public static Habitacion crear(String numero, TipoHabitacion tipoHabitacion,
                                   Double precio, Integer capacidad) {
        String numeroLimpio = validarDatos(numero, tipoHabitacion, precio, capacidad);

        return Habitacion.builder()
                .numero(numeroLimpio)
                .tipoHabitacion(tipoHabitacion)
                .precio(precio)
                .estadoHabitacion(EstadoHabitacion.DISPONIBLE)
                .capacidad(capacidad)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    public void actualizar(String numero, TipoHabitacion tipoHabitacion,
                           Double precio, Integer capacidad) {
        this.numero = validarDatos(numero, tipoHabitacion, precio, capacidad);
        this.tipoHabitacion = tipoHabitacion;
        this.precio = precio;
        this.capacidad = capacidad;
    }

    public void cambiarEstado(EstadoHabitacion nuevoEstado) {
        if (nuevoEstado == null) {
            throw new DatoInvalidoException("El estado de la habitación es obligatorio");
        }
        this.estadoHabitacion = nuevoEstado;
    }

    public void eliminarLogicamente() {
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    private static String validarDatos(String numero, TipoHabitacion tipoHabitacion,
                                       Double precio, Integer capacidad) {
        StringCustomUtils.validarTamanio(numero, 1, 10, "El número de habitación debe tener entre 1 y 10 caracteres");
        String numeroLimpio = numero.trim();
        if (!numeroLimpio.matches("^[1-9][0-9]*$")) {
            throw new DatoInvalidoException("El número de habitación debe ser un entero mayor a 0");
        }
        if (tipoHabitacion == null) {
            throw new DatoInvalidoException("El tipo de habitación es obligatorio");
        }
        ValoresNumericosUtils.validarNumeroRequerido(precio, "El precio es obligatorio");
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor a 0");
        }
        ValoresNumericosUtils.validarEnteroPositivo(capacidad, "La capacidad mínima debe ser 1");
        return numeroLimpio;
    }
}