package com.alejandro.huespedes.service;

import com.ossiel.commons.dto.huespedes.HuespedRequest;
import com.ossiel.commons.dto.huespedes.HuespedResponse;

import java.util.List;

public class HuespedServiceImpl implements HuespedService{
    @Override
    public HuespedResponse obtenerHuespedPorIdSinEstado(Long id) {
        return null;
    }

    @Override
    public void actualizarTipoDocumentoDelHuesped(Long idMedico, Long idDespinibilidad) {

    }

    @Override
    public List<HuespedResponse> listar() {
        return List.of();
    }

    @Override
    public HuespedResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    public HuespedResponse registrar(HuespedRequest request) {
        return null;
    }

    @Override
    public HuespedResponse actualizar(HuespedRequest request, Long id) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
