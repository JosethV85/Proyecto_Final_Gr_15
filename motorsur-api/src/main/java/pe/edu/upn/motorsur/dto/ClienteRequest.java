package pe.edu.upn.motorsur.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(min = 3, max = 120, message = "Los nombres deben tener entre 3 y 120 caracteres")
        String nombres,

        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 dígitos")
        String dni,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "9\\d{8}", message = "El teléfono debe tener 9 dígitos y empezar con 9")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        String correo) {
}
