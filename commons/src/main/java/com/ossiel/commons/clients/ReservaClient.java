package com.ossiel.commons.clients;

import com.ossiel.commons.configuration.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reservas", configuration = FeignClientConfig.class)
public interface ReservaClient {

    @GetMapping("/internas/huesped/{idHuesped}/reservas-vigentes")
    boolean tieneReservasVigentesPorHuesped(
            @PathVariable Long idHuesped);

    @GetMapping("/internas/habitacion/{idHabitacion}/numero-personas")
    Integer obtenerNumeroPersonasReservaVigente(
            @PathVariable Long idHabitacion);
}
