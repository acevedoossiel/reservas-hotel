package com.alejandro.huespedes.controller;

import com.alejandro.huespedes.service.HuespedService;
import com.ossiel.commons.controller.CrudController;
import com.ossiel.commons.docs.ProblemaDoc;
import com.ossiel.commons.dto.huespedes.HuespedRequest;
import com.ossiel.commons.dto.huespedes.HuespedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Huéspedes", description = "Gestión de huéspedes")
public class HuespedController extends CrudController<HuespedRequest, HuespedResponse, HuespedService> {

    public HuespedController(HuespedService service) {
        super(service);
    }

    @GetMapping("/id-huesped/{id}")
    @Operation(summary = "Obtener huésped por ID sin importar su estado de registro")
    @ApiResponse(responseCode = "200", description = "Huésped encontrado")
    @ApiResponse(responseCode = "404", description = "El huésped no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HuespedResponse> obtenerHuespedPorIdSinEstado(

            @Parameter(description = "Id del huésped", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerHuespedPorIdSinEstado(id));
    }
}