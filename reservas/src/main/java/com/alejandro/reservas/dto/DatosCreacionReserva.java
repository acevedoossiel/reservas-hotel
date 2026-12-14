package com.alejandro.reservas.dto;

import com.ossiel.commons.dto.reservas.ReservaRequest;

public record DatosCreacionReserva(
        ReservaRequest request,
        Double precioNoche
) {
}