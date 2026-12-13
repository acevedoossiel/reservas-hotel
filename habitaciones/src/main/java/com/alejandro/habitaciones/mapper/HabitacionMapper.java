package com.alejandro.habitaciones.mapper;

import com.alejandro.habitaciones.entity.Habitacion;
import com.ossiel.commons.dto.habitaciones.HabitacionRequest;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.enums.TipoHabitacion;
import com.ossiel.commons.mappers.CommonMapper;
import org.springframework.stereotype.Component;

@Component
public class HabitacionMapper implements CommonMapper<HabitacionRequest, HabitacionResponse, Habitacion> {

    @Override
    public Habitacion requestAEntidad(HabitacionRequest request) {
        if (request == null) return null;

        TipoHabitacion tipo = TipoHabitacion.obtenerTipoHabitacionPorCodigo(request.idTipo());

        return Habitacion.crear(
                request.numero(),
                tipo,
                request.precio(),
                request.capacidad()
        );
    }

    @Override
    public HabitacionResponse entidadAResponse(Habitacion entidad) {
        if (entidad == null) return null;

        return new HabitacionResponse(
                entidad.getId(),
                entidad.getNumero(),
                entidad.getTipoHabitacion().getDescripcion(),
                entidad.getPrecio(),
                entidad.getEstadoHabitacion().getDescripcion(),
                entidad.getCapacidad(),
                entidad.getEstadoRegistro().name()
        );
    }
}