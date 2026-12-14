package com.alejandro.reservas.mapper;

import com.alejandro.reservas.dto.DatosCreacionReserva;
import com.alejandro.reservas.entity.Reserva;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.dto.reservas.ReservaResponse;
import com.ossiel.commons.mappers.CommonMapper;
import org.springframework.stereotype.Component;

@Component
public class ReservaMapper implements CommonMapper<DatosCreacionReserva, ReservaResponse, Reserva> {

    @Override
    public Reserva requestAEntidad(DatosCreacionReserva datos) {
        return datos == null
                ? null
                : Reserva.crear(
                datos.request().idHuesped(),
                datos.request().idHabitacion(),
                datos.request().fechaEntrada(),
                datos.request().fechaSalida(),
                datos.request().numeroPersonas(),
                datos.precioNoche());
    }

    @Override
    public ReservaResponse entidadAResponse(Reserva entidad) {
        return entidadAResponse(entidad, null, null);
    }

    public ReservaResponse entidadAResponse(
            Reserva entidad, HuespedResponse huesped, HabitacionResponse habitacion) {

        return entidad == null
                ? null
                : new ReservaResponse(
                entidad.getId(),
                huesped,
                habitacion,
                entidad.getFechaEntrada(),
                entidad.getFechaSalida(),
                entidad.getNumeroPersonas(),
                entidad.getPrecioNoche(),
                entidad.getPrecioTotal(),
                entidad.getEstadoReserva().getCodigo(),
                entidad.getEstadoReserva().name(),
                entidad.getEstadoRegistro()
        );
    }
}