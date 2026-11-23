package pe.edu.upn.motorsur.dto;

import jakarta.validation.constraints.NotNull;
import pe.edu.upn.motorsur.model.EstadoOrden;

public record EstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoOrden estado) {
}
