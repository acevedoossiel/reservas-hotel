package com.ossiel.commons.enums;

import com.ossiel.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;


@RequiredArgsConstructor
@Getter
public enum TipoDocumento {
    INE(1L, "INE"),
    LICENCIA(2L, "Licencia"),
    PASAPORTE(3L, "Pasaporte");

    private final Long codigo;

    private final String descripcion;

    public static TipoDocumento obtenerTipoDocumentoPorCodigo(Long codigo) {
        for (TipoDocumento tipoDocumento : values()) {
            if (Objects.equals(tipoDocumento.codigo, codigo))
                return tipoDocumento;
        }
        throw new DatoInvalidoException("Código de documento no válido: " + codigo);
    }
}

