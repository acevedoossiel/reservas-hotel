package com.ossiel.commons.clients;

import com.ossiel.commons.configuration.FeignClientConfig;
import com.ossiel.commons.dto.habitaciones.HabitacionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "habitaciones", configuration = FeignClientConfig.class)
public interface HabitacionClient {

    @GetMapping("/{id}")
    HabitacionResponse obtenerHabitacionActivaPorId(@PathVariable Long id);

    @GetMapping("/id-habitacion/{id}")
    HabitacionResponse obtenerHabitacionSinEstadoPorId(@PathVariable Long id);

    @PatchMapping("/internas/{idHabitacion}/estado/{idEstado}")
    void actualizarEstadoAutomatico(
            @PathVariable Long idHabitacion,
            @PathVariable Long idEstado
    );
}
