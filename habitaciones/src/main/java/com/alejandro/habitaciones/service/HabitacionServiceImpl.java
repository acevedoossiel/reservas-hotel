package com.alejandro.habitaciones.service;

import com.alejandro.habitaciones.entity.Habitacion;
import com.alejandro.habitaciones.mapper.HabitacionMapper;
import com.alejandro.habitaciones.repository.HabitacionRepository;
import com.ossiel.commons.clients.ReservaClient;
import com.ossiel.commons.dto.habitaciones.HabitacionRequest;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.enums.EstadoHabitacion;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.TipoHabitacion;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class HabitacionServiceImpl implements HabitacionService {

    private final HabitacionRepository habitacionRepository;
    private final ReservaClient reservaClient;
    private final HabitacionMapper habitacionMapper;



    @Override
    @Transactional(readOnly = true)
    public List<HabitacionResponse> listar() {
        return habitacionRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(habitacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerPorId(Long id) {
        Habitacion habitacion = obtenerActivaPorId(id);
        return habitacionMapper.entidadAResponse(habitacion);
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerHabitacionPorIdSinEstado(Long id) {
        Habitacion habitacion = habitacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La habitación con id " + id + " no existe"));
        return habitacionMapper.entidadAResponse(habitacion);
    }

    @Override
    public HabitacionResponse registrar(HabitacionRequest request) {
        String numeroLimpio = request.numero().trim();
        if (habitacionRepository.existsByNumeroAndEstadoRegistro(numeroLimpio, EstadoRegistro.ACTIVO)) {
            throw new ConflictoException("Ya existe una habitación activa con el número " + numeroLimpio);
        }

        Habitacion habitacion = habitacionMapper.requestAEntidad(request);
        Habitacion guardada = habitacionRepository.save(habitacion);
        log.info("Habitación registrada con id {} y número {}", guardada.getId(), guardada.getNumero());
        return habitacionMapper.entidadAResponse(guardada);
    }

    @Override
    public HabitacionResponse actualizar(HabitacionRequest request, Long id) {
        Habitacion habitacion = obtenerActivaPorId(id);

        String numeroLimpio = request.numero().trim();
        if (habitacionRepository.existsByNumeroAndEstadoRegistroAndIdNot(numeroLimpio, EstadoRegistro.ACTIVO, id)) {
            throw new ConflictoException("Ya existe otra habitación activa con el número " + numeroLimpio);
        }

        // TODO: Cuando creemos ReservaClient en commons, validar aquí que si la habitación tiene una reserva
        // vigente (CONFIRMADA o EN_CURSO), request.capacidad() no sea menor a reserva.numeroPersonas() (409).

        TipoHabitacion tipo = TipoHabitacion.obtenerTipoHabitacionPorCodigo(request.idTipo());
        habitacion.actualizar(numeroLimpio, tipo, request.precio(), request.capacidad());

        Habitacion actualizada = habitacionRepository.save(habitacion);
        return habitacionMapper.entidadAResponse(actualizada);
    }

    @Override
    public void cambiarEstadoManual(Long idHabitacion, Long idEstado) {
        EstadoHabitacion destino = EstadoHabitacion.obtenerEstadoHabitacionPorCodigo(idEstado);
        Habitacion habitacion = obtenerActivaPorId(idHabitacion);
        EstadoHabitacion origen = habitacion.getEstadoHabitacion();

        // Regla 4.2: No manual hacia OCUPADA, no desde OCUPADA, no al mismo estado -> 409
        if (destino == EstadoHabitacion.OCUPADA
                || origen == EstadoHabitacion.OCUPADA
                || origen == destino) {
            throw new ConflictoException(
                    "No se permite cambiar manualmente el estado de " + origen.name() + " a " + destino.name()
            );
        }

        habitacion.cambiarEstado(destino);
        habitacionRepository.save(habitacion);
    }

    @Override
    public void cambiarEstadoAutomatico(Long idHabitacion, Long idEstado) {
        EstadoHabitacion destino = EstadoHabitacion.obtenerEstadoHabitacionPorCodigo(idEstado);
        Habitacion habitacion = obtenerActivaPorId(idHabitacion);
        habitacion.cambiarEstado(destino);
        habitacionRepository.save(habitacion);
    }

    @Override
    public void eliminar(Long id) {
        Habitacion habitacion = obtenerActivaPorId(id);

        // Regla 6.3: Una habitación OCUPADA no puede eliminarse -> 409
        if (habitacion.getEstadoHabitacion() == EstadoHabitacion.OCUPADA) {
            throw new ConflictoException("No se puede eliminar una habitación que se encuentra OCUPADA");
        }

        habitacion.eliminarLogicamente();
        habitacionRepository.save(habitacion);
    }

    private Habitacion obtenerActivaPorId(Long id) {
        return habitacionRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("La habitación con id " + id + " no existe"));
    }
}