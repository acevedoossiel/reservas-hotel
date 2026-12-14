package com.alejandro.reservas.service;

import com.ossiel.commons.dto.reservas.ReservaRequest;
import com.ossiel.commons.dto.reservas.ReservaResponse;
import com.ossiel.commons.enums.EstadoReserva;
import com.ossiel.commons.service.CrudService;

import java.util.List;
import java.util.Map;

public interface ReservaService extends CrudService<ReservaRequest, ReservaResponse> {

    void actualizarEstadoReserva(Long idReserva, Long idEstado);

    boolean tieneReservasVigentesPorHuesped(Long idHuesped);

    Integer obtenerNumeroPersonasReservaVigente(Long idHabitacion);

    List<ReservaResponse> obtenerReporteHistorico();

    Map<EstadoReserva, List<ReservaResponse>> obtenerReportePorEstado();
}