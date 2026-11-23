package pe.edu.upn.motorsur.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RepuestoRequest(
        @NotBlank(message = "El nombre del repuesto es obligatorio")
        @Size(max = 100, message = "El nombre del repuesto no puede superar los 100 caracteres")
        String nombre,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer cantidad,

        @NotNull(message = "El precio unitario es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor que 0")
        BigDecimal precioUnitario) {
}
