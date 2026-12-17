package com.alejandro.huespedes.mapper;

import com.alejandro.huespedes.entity.Huesped;
import com.ossiel.commons.dto.huespedes.HuespedRequest;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.enums.TipoDocumento;
import com.ossiel.commons.mappers.CommonMapper;
import org.springframework.stereotype.Component;


@Component
public class HuespedMapper implements CommonMapper<HuespedRequest, HuespedResponse, Huesped> {
    @Override
    public Huesped requestAEntidad(HuespedRequest request) {
        return request == null
                ? null
                : Huesped.crear(
                request.nombre(),
                request.apellido(),
                request.email(),
                request.telefono(),
                TipoDocumento.obtenerTipoDocumentoPorCodigo(
                        request.idTipoDocumento()),
                request.numeroDocumento(),
                request.nacionalidad());
    }

    @Override
    public HuespedResponse entidadAResponse(Huesped entidad) {
        return entidad == null
                ? null
                : new HuespedResponse(
                        entidad.getId(),
                        entidad.getNombre(),
                        entidad.getApellido(),
                        entidad.getEmail(),
                        entidad.getTelefono(),
                        entidad.getTipoDocumento().getCodigo(),
                        entidad.getTipoDocumento().getDescripcion(),
                        entidad.getNumeroDocumento(),
                        entidad.getNacionalidad(),
                        entidad.getEstadoRegistro()
        );
    }
}

