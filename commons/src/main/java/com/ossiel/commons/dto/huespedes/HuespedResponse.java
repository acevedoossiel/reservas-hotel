package com.ossiel.commons.dto.huespedes;


import com.ossiel.commons.enums.EstadoRegistro;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un huésped")
public record HuespedResponse(

        @Schema(description = "Identificador único del huésped ", example = "1")
        Long id,

        @Schema(description = "Nombre del huésped", example = "Alejandro")
        String nombre,

        @Schema(description = "Apellido del huésped", example = "Mejia")
        String apellido,

        @Schema(description = "Correo electrónico del huésped", example = "alejandro.mejia@example.com")
        String email,

        @Schema(description = "Número telefónico de contacto del huésped", example = "2412431221")
        String telefono,

        @Schema(description = "Identiicador del tipo de documento asociado al huésped", example = "1")
        Long idTipoDocumento,

        @Schema(description = "Tipo de documento de identificación del huésped", example = "INE")
        String tipoDocumento,

        @Schema(description = "Número del documento de identificación del huésped", example = "12345678")
        String numeroDocumento,

        @Schema(description = "Nacionalidad del huésped", example = "Mexicana")
        String nacionalidad,

        @Schema(description = "Estado del registro del huésped", example = "ACTIVO")
        EstadoRegistro estadoRegistro
) {
}
