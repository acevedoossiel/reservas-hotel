package com.alejandro.reservas.service;

import com.alejandro.reservas.dto.DatosCreacionReserva;
import com.alejandro.reservas.entity.Reserva;
import com.alejandro.reservas.mapper.ReservaMapper;
import com.alejandro.reservas.repository.ReservaRepository;
import com.ossiel.commons.clients.HabitacionClient;
import com.ossiel.commons.clients.HuespedClient;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.dto.reservas.ReservaRequest;
import com.ossiel.commons.dto.reservas.ReservaResponse;
import com.ossiel.commons.enums.EstadoHabitacion;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.EstadoReserva;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservaServiceImpl implements ReservaService{


    private final ReservaRepository reservaRepository;

    private final ReservaMapper reservaMapper;

    private final HuespedClient huespedClient;

    private final HabitacionClient habitacionClient;


    @Override
    @Transactional(readOnly = true)
    public boolean tieneReservasVigentesPorHuesped(Long idHuesped) {

        log.info("Validando reservas vigentes del huésped con id: {}", idHuesped);

        return reservaRepository.existsByIdHuespedAndEstadoReservaInAndEstadoRegistro(
                idHuesped,
                EstadoReserva.obtenerEstadosVigentes(),
                EstadoRegistro.ACTIVO);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer obtenerNumeroPersonasReservaVigente(Long idHabitacion) {

        log.info("Buscando reserva vigente de la habitación con id: {}", idHabitacion);

        return reservaRepository.findByIdHabitacionAndEstadoReservaInAndEstadoRegistro(
                        idHabitacion,
                        EstadoReserva.obtenerEstadosVigentes(),
                        EstadoRegistro.ACTIVO)
                .map(Reserva::getNumeroPersonas)
                .orElse(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> obtenerReporteHistorico() {

        log.info("Obteniendo reporte histórico de reservas...");

        return reservaRepository.findAll().stream()
                .map(reserva -> reservaMapper.entidadAResponse(
                        reserva,
                        obtenerHuespedSinEstado(reserva.getIdHuesped()),
                        obtenerHabitacionSinEstado(reserva.getIdHabitacion())
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<EstadoReserva, List<ReservaResponse>> obtenerReportePorEstado() {

        log.info("Obteniendo reporte de reservas agrupadas por estado...");

        return obtenerReporteHistorico().stream()
                .collect(Collectors.groupingBy(
                        reserva -> EstadoReserva.obtenerEstadoReservaPorCodigo(
                                reserva.idEstado()),
                        () -> new EnumMap<>(EstadoReserva.class),
                        Collectors.toList()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> listar() {

        log.info("Listando todas las reservas activas");

        return reservaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(reserva -> reservaMapper.entidadAResponse(
                        reserva,
                        huespedClient.obtenerHuespedActivoPorId(reserva.getIdHuesped()),
                        habitacionClient.obtenerHabitacionActivaPorId(reserva.getIdHabitacion())
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaResponse obtenerPorId(Long id) {

        Reserva reserva = obtenerReservaActivaPorId(id);

        return reservaMapper.entidadAResponse(
                reserva,
                obtenerHuespedSinEstado(reserva.getIdHuesped()),
                obtenerHabitacionSinEstado(reserva.getIdHabitacion()));
    }

    @Override
    public ReservaResponse registrar(ReservaRequest request) {

        log.info("Registrando nueva reserva...");

        HuespedResponse huesped = obtenerHuespedSinEstado(request.idHuesped());

        validarHuespedActivo(huesped);

        HabitacionResponse habitacion = obtenerHabitacionSinEstado(
                request.idHabitacion());

        validarHabitacionActivaDisponible(habitacion);

        validarCapacidadHabitacion(habitacion, request.numeroPersonas());

        cambiarEstadoHabitacionSegunEstadoReserva(
                habitacion.id(), EstadoReserva.CONFIRMADA);

        try {

            Reserva reserva = reservaMapper.requestAEntidad(
                    new DatosCreacionReserva(request, habitacion.precio()));

            reservaRepository.saveAndFlush(reserva);

            log.info("Nueva reserva registrada con id: {}", reserva.getId());

            return reservaMapper.entidadAResponse(
                    reserva,
                    huesped,
                    obtenerHabitacionSinEstado(habitacion.id()));

        } catch (RuntimeException e) {

            compensarEstadoHabitacion(
                    habitacion.id(), EstadoHabitacion.DISPONIBLE);

            throw e;
        }
    }



    private void compensarEstadoHabitacion(
            Long idHabitacion, EstadoHabitacion estadoAnterior) {

        try {

            log.warn("Revirtiendo estado de la habitación con id: {}", idHabitacion);

            actualizarEstadoHabitacion(
                    idHabitacion, estadoAnterior.getCodigo());

        } catch (RuntimeException e) {

            log.error("Error al revertir el estado de la habitación con id: {}",
                    idHabitacion, e);
        }
    }

    @Override
    public ReservaResponse actualizar(ReservaRequest request, Long id) {

        Reserva reserva = obtenerReservaActivaPorId(id);

        log.info("Actualizando reserva con id: {}", id);

        reserva.actualizar(
                request.idHuesped(),
                request.idHabitacion(),
                request.fechaEntrada(),
                request.fechaSalida(),
                request.numeroPersonas());

        reservaRepository.saveAndFlush(reserva);

        log.info("Reserva con id {} actualizada", id);

        return reservaMapper.entidadAResponse(
                reserva,
                obtenerHuespedSinEstado(reserva.getIdHuesped()),
                obtenerHabitacionSinEstado(reserva.getIdHabitacion()));
    }


    @Override
    public void actualizarEstadoReserva(Long idReserva, Long idEstado) {

        Reserva reserva = obtenerReservaActivaPorId(idReserva);

        log.info("Actualizando estado de la reserva con id: {}", idReserva);

        EstadoReserva nuevoEstado = EstadoReserva.obtenerEstadoReservaPorCodigo(
                idEstado);

        reserva.actualizarEstadoReserva(nuevoEstado);

        cambiarEstadoHabitacionSegunEstadoReserva(
                reserva.getIdHabitacion(), nuevoEstado);

        try {

            reservaRepository.saveAndFlush(reserva);

            log.info("Estado de la reserva con id {} actualizado a {}",
                    idReserva, nuevoEstado);

        } catch (RuntimeException e) {

            if (nuevoEstado == EstadoReserva.FINALIZADA ||
                    nuevoEstado == EstadoReserva.CANCELADA)
                compensarEstadoHabitacion(
                        reserva.getIdHabitacion(), EstadoHabitacion.OCUPADA);

            throw e;
        }
    }


    @Override
    public void eliminar(Long id) {

        Reserva reserva = obtenerReservaActivaPorId(id);

        log.info("Eliminando reserva con id: {}", id);

        reserva.eliminar();

        reservaRepository.saveAndFlush(reserva);

        log.info("Reserva con id {} ha sido marcada como eliminada", id);
    }

    private Reserva obtenerReservaActivaPorId(Long id) {

        log.info("Buscando reserva activa con id: {}", id);

        return reservaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva activa no encontrada con id: " + id));
    }


    private HuespedResponse obtenerHuespedSinEstado(Long id) {

        log.info("Buscando huésped sin estado con id {} en el servicio remoto...", id);

        return huespedClient.obtenerHuespedSinEstadoPorId(id);
    }


    private HabitacionResponse obtenerHabitacionSinEstado(Long id) {

        log.info("Buscando habitación sin estado con id {} en el servicio remoto...", id);

        return habitacionClient.obtenerHabitacionSinEstadoPorId(id);
    }

    private void validarHuespedActivo(HuespedResponse huesped) {

        log.info("Validando si el huésped está activo...");

        if (huesped.estadoRegistro() != EstadoRegistro.ACTIVO)
            throw new ConflictoException(
                    "El huésped no se encuentra activo");
    }

    private void validarHabitacionActivaDisponible(HabitacionResponse habitacion) {

        log.info("Validando si la habitación está activa...");

        if (!EstadoRegistro.ACTIVO.name().equals(habitacion.estadoRegistro()))
            throw new ConflictoException(
                    "La habitación no se encuentra activa");

        log.info("Validando disponibilidad de la habitación...");

        if (!EstadoHabitacion.DISPONIBLE.getDescripcion()
                .equals(habitacion.estadoHabitacion()))
            throw new ConflictoException(
                    "La habitación no se encuentra disponible");
    }


    private void validarCapacidadHabitacion(
            HabitacionResponse habitacion, Integer numeroPersonas) {

        log.info("Validando capacidad de la habitación...");

        if (numeroPersonas > habitacion.capacidad())
            throw new ConflictoException(
                    "El número de personas excede la capacidad de la habitación");
    }

    private void actualizarEstadoHabitacion(Long idHabitacion, Long idEstado) {

        log.info("Actualizando estado de la habitación en el servicio remoto...");

        habitacionClient.actualizarEstadoAutomatico(idHabitacion, idEstado);

        log.info("Estado de la habitación actualizado en el servicio remoto");
    }

    private void cambiarEstadoHabitacionSegunEstadoReserva(
            Long idHabitacion, EstadoReserva estadoReserva) {

        switch (estadoReserva) {

            case CONFIRMADA ->
                    actualizarEstadoHabitacion(
                            idHabitacion, EstadoHabitacion.OCUPADA.getCodigo());

            case FINALIZADA ->
                    actualizarEstadoHabitacion(
                            idHabitacion, EstadoHabitacion.LIMPIEZA.getCodigo());

            case CANCELADA ->
                    actualizarEstadoHabitacion(
                            idHabitacion, EstadoHabitacion.DISPONIBLE.getCodigo());

            case EN_CURSO ->
                    log.info("La habitación con id {} permanece ocupada", idHabitacion);
        }
    }
}
