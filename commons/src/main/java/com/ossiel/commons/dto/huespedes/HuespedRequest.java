package com.ossiel.commons.dto.huespedes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para registrar un huésped ")
public record HuespedRequest(

        @Schema(description = "Nombre del huésped", example = "Alejandro")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 2, max = 50, message = "El nombre debe contener entre 2 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido del huésped", example = "Mejia")
        @NotBlank(message = "El apellido es requerido")
        @Size(min = 2, max = 50, message = "El apellido debe contener entre 2 y 50 caracteres")
        String apellido,

        @Schema(description = "Correo electrónico del huésped", example = "alejandro.mejia@example.com")
        @NotBlank(message = "El email es requerido")
        @Size(min = 2, max = 100, message = "El email debe tener entre 2 y 100 caracteres")
        @Email(message = "El email debe tener el formato correcto (correo@dominio)")
        String email,

        @Schema(description = "Número telefónico de contacto. Debe contener exactamente 10 dígitos",
                example = "2221234567", pattern = "^[0-9]{10}$")
        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono debe contener solo 10 dígitos numéricos")
        String telefono,




        @Schema(description = "Identificador del tipo de documento asociada al huésped",
                example = "3", minimum = "1")
        @NotNull(message = "El id del tipo de documento es requerido")
        @Positive(message = "El id del tipo de documento debe de ser positivo")
        Long idTipoDocumento,

        @Schema(description = "Número del documento", example = "123456789")
        @NotBlank(message = "El número de documento es requerido")
        @Size(min = 8, max = 20, message = "El número de documento debe tener entre 8 y 20 caracteres")
        String numeroDocumento,

        @Schema(description = "Nacionalidad del huésped", example = "México")
        @NotBlank(message = "La nacionalidad del huésped es requerida")
        @Size(min = 2, max = 100, message = "La nacionalidad debe tener entre 2 y 100 caracteres")
        String nacionalidad

) {

}
