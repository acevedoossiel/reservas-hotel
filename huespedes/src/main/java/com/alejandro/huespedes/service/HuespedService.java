package com.alejandro.huespedes.service;

import com.ossiel.commons.dto.huespedes.HuespedRequest;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import com.ossiel.commons.service.CrudService;

public interface HuespedService extends CrudService<HuespedRequest, HuespedResponse> {

    HuespedResponse obtenerHuespedPorIdSinEstado(Long id);

    void actualizarTipoDocumentoDelHuesped(Long idMedico, Long idDespinibilidad);
}
