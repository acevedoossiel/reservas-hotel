package com.alejandro.habitaciones.service;

import com.ossiel.commons.dto.habitaciones.HabitacionRequest;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.service.CrudService;

public interface HabitacionService extends CrudService<HabitacionRequest, HabitacionResponse> {

    HabitacionResponse obtenerHabitacionPorIdSinEstado(Long id);

    void cambiarEstadoManual(Long idHabitacion, Long idEstado);

    void cambiarEstadoAutomatico(Long idHabitacion, Long idEstado);
}