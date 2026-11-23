package pe.edu.upn.motorsur.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record OrdenRequest(
        @NotNull(message = "El vehículo es obligatorio")
        Long vehiculoId,

        @NotNull(message = "El mecánico es obligatorio")
        Long mecanicoId,

        @NotNull(message = "La fecha estimada de entrega es obligatoria")
        @FutureOrPresent(message = "La fecha estimada de entrega no puede ser anterior a hoy")
        LocalDate fechaEstimadaEntrega,

        @NotBlank(message = "La descripción del problema es obligatoria")
        @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres")
        String descripcion) {
}
