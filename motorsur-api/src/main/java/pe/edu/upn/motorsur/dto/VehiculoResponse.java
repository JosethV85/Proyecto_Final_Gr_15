package pe.edu.upn.motorsur.dto;

public record VehiculoResponse(Long id, String placa, String marca, String modelo, Integer anio,
                               Long clienteId, String cliente) {
}
