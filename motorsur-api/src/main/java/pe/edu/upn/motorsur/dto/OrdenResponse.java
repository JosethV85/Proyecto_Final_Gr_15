package pe.edu.upn.motorsur.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import pe.edu.upn.motorsur.model.EstadoOrden;

public record OrdenResponse(Long id, String codigo, Long vehiculoId, String placa, String cliente,
                            Long mecanicoId, String mecanico, String descripcion,
                            LocalDateTime fechaIngreso, LocalDate fechaEstimadaEntrega,
                            EstadoOrden estado, List<RepuestoResponse> repuestos,
                            BigDecimal totalRepuestos) {
}
