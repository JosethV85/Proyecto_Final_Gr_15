package pe.edu.upn.motorsur.dto;

import java.math.BigDecimal;

public record RepuestoResponse(Long id, String nombre, Integer cantidad,
                               BigDecimal precioUnitario, BigDecimal subtotal) {
}
