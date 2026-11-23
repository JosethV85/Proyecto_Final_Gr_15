package pe.edu.upn.motorsur.mapper;

import java.math.BigDecimal;
import java.util.List;
import pe.edu.upn.motorsur.dto.ClienteResponse;
import pe.edu.upn.motorsur.dto.MecanicoResponse;
import pe.edu.upn.motorsur.dto.OrdenResponse;
import pe.edu.upn.motorsur.dto.RepuestoResponse;
import pe.edu.upn.motorsur.dto.VehiculoResponse;
import pe.edu.upn.motorsur.model.Cliente;
import pe.edu.upn.motorsur.model.DetalleRepuesto;
import pe.edu.upn.motorsur.model.Mecanico;
import pe.edu.upn.motorsur.model.Orden;
import pe.edu.upn.motorsur.model.Vehiculo;

public final class Mapeador {

    private Mapeador() {
    }

    public static ClienteResponse clienteADto(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombres(), c.getDni(), c.getTelefono(), c.getCorreo());
    }

    public static VehiculoResponse vehiculoADto(Vehiculo v) {
        return new VehiculoResponse(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnio(),
                v.getCliente().getId(), v.getCliente().getNombres());
    }

    public static MecanicoResponse mecanicoADto(Mecanico m) {
        return new MecanicoResponse(m.getId(), m.getNombres(), m.isActivo());
    }

    public static RepuestoResponse repuestoADto(DetalleRepuesto d) {
        return new RepuestoResponse(d.getId(), d.getNombre(), d.getCantidad(),
                d.getPrecioUnitario(), d.getSubtotal());
    }

    public static OrdenResponse ordenADto(Orden o) {
        List<RepuestoResponse> repuestos = o.getRepuestos().stream()
                .map(Mapeador::repuestoADto)
                .toList();
        BigDecimal total = repuestos.stream()
                .map(RepuestoResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OrdenResponse(o.getId(), String.format("OS-%04d", o.getId()),
                o.getVehiculo().getId(), o.getVehiculo().getPlaca(), o.getVehiculo().getCliente().getNombres(),
                o.getMecanico().getId(), o.getMecanico().getNombres(), o.getDescripcion(),
                o.getFechaIngreso(), o.getFechaEstimadaEntrega(), o.getEstado(), repuestos, total);
    }
}
