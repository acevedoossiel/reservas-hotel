package com.alejandro.huespedes.repository;

import com.alejandro.huespedes.entity.Huesped;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HuespedRepository extends JpaRepository<Huesped, Long> {

    List<Huesped> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Huesped> findByIdAndEstadoRegistro(
            Long id, EstadoRegistro estadoRegistro);

    // Validaciones al crear

    boolean existsByEmailIgnoreCaseAndEstadoRegistro(
            String email, EstadoRegistro estadoRegistro);

    boolean existsByTelefonoAndEstadoRegistro(
            String telefono, EstadoRegistro estadoRegistro);

    boolean existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistro(
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            EstadoRegistro estadoRegistro
    );

    // Validaciones al actualizar

    boolean existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
            String email,
            EstadoRegistro estadoRegistro,
            Long id
    );

    boolean existsByTelefonoAndEstadoRegistroAndIdNot(
            String telefono,
            EstadoRegistro estadoRegistro,
            Long id
    );

    boolean existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistroAndIdNot(
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            EstadoRegistro estadoRegistro,
            Long id
    );
}