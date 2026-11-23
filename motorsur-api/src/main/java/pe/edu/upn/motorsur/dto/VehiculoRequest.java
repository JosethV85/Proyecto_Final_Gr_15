package pe.edu.upn.motorsur.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VehiculoRequest(
        @NotBlank(message = "La placa es obligatoria")
        @Pattern(regexp = "(?i)[A-Z0-9]{3}-\\d{3}", message = "La placa debe tener el formato ABC-123")
        String placa,

        @NotBlank(message = "La marca es obligatoria")
        @Size(min = 2, max = 50, message = "La marca debe tener entre 2 y 50 caracteres")
        String marca,

        @NotBlank(message = "El modelo es obligatorio")
        @Size(min = 2, max = 50, message = "El modelo debe tener entre 2 y 50 caracteres")
        String modelo,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1990, message = "El año debe ser 1990 o posterior")
        Integer anio,

        @NotNull(message = "El cliente es obligatorio")
        Long clienteId) {
}
