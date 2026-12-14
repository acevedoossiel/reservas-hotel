package com.alejandro.huespedes.service;


import com.alejandro.huespedes.entity.Huesped;
import com.alejandro.huespedes.mapper.HuespedMapper;
import com.alejandro.huespedes.repository.HuespedRepository;
import com.ossiel.commons.clients.ReservaClient;
import com.ossiel.commons.dto.huespedes.HuespedRequest;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.enums.TipoDocumento;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HuespedServiceImpl implements HuespedService {

    private final HuespedRepository huespedRepository;

    private final HuespedMapper huespedMapper;
    private final ReservaClient reservaClient;

    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerHuespedPorIdSinEstado(Long id) {

        log.info("Buscando huésped sin estado con id: {}", id);

        return huespedMapper.entidadAResponse(huespedRepository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException(
                        "Huésped no encontrado con id: " + id)
        ));
    }


    @Override
    @Transactional(readOnly = true)
    public List<HuespedResponse> listar() {
        log.info("Listando todos los huéspedes activos");

        return huespedRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(huespedMapper::entidadAResponse).toList();
    }


    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerPorId(Long id) {
        return huespedMapper.entidadAResponse(obtenerHuespedActivoPorId(id));
    }

    @Override
    public HuespedResponse registrar(HuespedRequest request) {
        log.info("Registrando nuevo huésped: {}", request.nombre());

        validarDatosUnicos(request);

        Huesped huesped = huespedMapper.requestAEntidad(request);

        huespedRepository.saveAndFlush(huesped);

        log.info("Nuevo huésped registrado: {}", huesped.obtenerNombreCompleto());

        return huespedMapper.entidadAResponse(huesped);
    }

    @Override
    public HuespedResponse actualizar(HuespedRequest request, Long id) {
        Huesped huesped = obtenerHuespedActivoPorId(id);

        validarCambiosUnicos(request, id);

        log.info("Actualizando huésped activo con id: {}", id);

        huesped.actualizar(
                request.nombre(),
                request.apellido(),
                request.email(),
                request.telefono(),
                TipoDocumento.obtenerTipoDocumentoPorCodigo(
                        request.idTipoDocumento()),
                request.numeroDocumento(),
                request.nacionalidad());

        huespedRepository.saveAndFlush(huesped);

        log.info("Huésped activo con id {} actualizado", id);

        return huespedMapper.entidadAResponse(huesped);
    }

    @Override
    public void eliminar(Long id) {

        Huesped huesped = obtenerHuespedActivoPorId(id);

        log.info("Validando reservas vigentes del huésped con id: {}", id);

        if (reservaClient.tieneReservasVigentesPorHuesped(id))
            throw new ConflictoException(
                    "No se puede eliminar un huésped con reservas confirmadas o en curso");

        log.info("Eliminando al huésped activo con id: {}", id);

        huesped.eliminar();

        huespedRepository.saveAndFlush(huesped);

        log.info("Huésped activo con id {} eliminado", id);
    }


    private Huesped obtenerHuespedActivoPorId(Long id) {

        log.info("Buscando huésped activo con id: {}", id);

        return huespedRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Huésped activo no encontrado con id: " + id));
    }

    private void validarDatosUnicos(HuespedRequest request) {

        log.info("Validando email único...");

        if (huespedRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el email: " + request.email());

        log.info("Validando teléfono único...");

        if (huespedRepository.existsByTelefonoAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el teléfono: " + request.telefono());

        log.info("Validando tipo y número de documento únicos...");

        if (huespedRepository.existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistro(
                TipoDocumento.obtenerTipoDocumentoPorCodigo(
                        request.idTipoDocumento()),
                request.numeroDocumento().trim(),
                EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el tipo y número de documento proporcionados");
    }

    private void validarCambiosUnicos(HuespedRequest request, Long id) {

        log.info("Validando cambio en email único...");

        if (huespedRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el email: " + request.email());

        log.info("Validando cambio en teléfono único...");

        if (huespedRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el teléfono: " + request.telefono());

        log.info("Validando cambio en tipo y número de documento únicos...");

        if (huespedRepository.existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistroAndIdNot(
                TipoDocumento.obtenerTipoDocumentoPorCodigo(
                        request.idTipoDocumento()),
                request.numeroDocumento().trim(),
                EstadoRegistro.ACTIVO,
                id))
            throw new ConflictoException(
                    "Ya existe un huésped activo registrado con el tipo y número de documento proporcionados");
    }
}

