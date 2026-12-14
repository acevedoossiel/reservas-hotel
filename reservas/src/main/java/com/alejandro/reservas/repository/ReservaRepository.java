package com.alejandro.reservas.repository;

import com.alejandro.reservas.entity.Reserva;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Reserva> findByIdAndEstadoRegistro(
            Long id, EstadoRegistro estadoRegistro);

    boolean existsByIdHuespedAndEstadoReservaInAndEstadoRegistro(
            Long idHuesped,
            Set<EstadoReserva> estados,
            EstadoRegistro estadoRegistro);

    Optional<Reserva> findByIdHabitacionAndEstadoReservaInAndEstadoRegistro(
            Long idHabitacion,
            Set<EstadoReserva> estados,
            EstadoRegistro estadoRegistro);
}