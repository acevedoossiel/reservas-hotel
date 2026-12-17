package com.ossiel.commons.clients;

import com.ossiel.commons.configuration.FeignClientConfig;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "huespedes", configuration = FeignClientConfig.class)
public interface HuespedClient {

    @GetMapping("/{id}")
    HuespedResponse obtenerHuespedActivoPorId(@PathVariable Long id);

    @GetMapping("/id-huesped/{id}")
    HuespedResponse obtenerHuespedSinEstadoPorId(@PathVariable Long id);
}
