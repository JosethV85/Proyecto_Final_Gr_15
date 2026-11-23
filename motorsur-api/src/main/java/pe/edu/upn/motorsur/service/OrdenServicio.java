package pe.edu.upn.motorsur.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upn.motorsur.dto.OrdenRequest;
import pe.edu.upn.motorsur.dto.OrdenResponse;
import pe.edu.upn.motorsur.dto.RepuestoRequest;
import pe.edu.upn.motorsur.mapper.Mapeador;
import pe.edu.upn.motorsur.model.DetalleRepuesto;
import pe.edu.upn.motorsur.model.EstadoOrden;
import pe.edu.upn.motorsur.model.Mecanico;
import pe.edu.upn.motorsur.model.Orden;
import pe.edu.upn.motorsur.model.Vehiculo;
import pe.edu.upn.motorsur.repository.MecanicoRepositorio;
import pe.edu.upn.motorsur.repository.OrdenRepositorio;
import pe.edu.upn.motorsur.repository.VehiculoRepositorio;

@Service
public class OrdenServicio {

    private final OrdenRepositorio ordenRepositorio;
    private final VehiculoRepositorio vehiculoRepositorio;
    private final MecanicoRepositorio mecanicoRepositorio;

    public OrdenServicio(OrdenRepositorio ordenRepositorio,
                         VehiculoRepositorio vehiculoRepositorio,
                         MecanicoRepositorio mecanicoRepositorio) {
        this.ordenRepositorio = ordenRepositorio;
        this.vehiculoRepositorio = vehiculoRepositorio;
        this.mecanicoRepositorio = mecanicoRepositorio;
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listar(EstadoOrden estado, String placa, Long mecanicoId) {
        String texto = (placa == null) ? "" : placa.trim().toLowerCase();
        return ordenRepositorio.findAllByOrderByFechaIngresoDesc().stream()
                .filter(o -> estado == null || o.getEstado() == estado)
                .filter(o -> texto.isEmpty() || o.getVehiculo().getPlaca().toLowerCase().contains(texto))
                .filter(o -> mecanicoId == null || o.getMecanico().getId().equals(mecanicoId))
                .map(Mapeador::ordenADto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> resumenPorEstado() {
        Map<String, Long> resumen = new LinkedHashMap<>();
        for (EstadoOrden e : EstadoOrden.values()) {
            resumen.put(e.name(), 0L);
        }
        for (Object[] fila : ordenRepositorio.contarPorEstado()) {
            resumen.put(((EstadoOrden) fila[0]).name(), (Long) fila[1]);
        }
        return resumen;
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorId(Long id) {
        return Mapeador.ordenADto(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> historialPorVehiculo(Long vehiculoId) {
        if (!vehiculoRepositorio.existsById(vehiculoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El vehículo no existe");
        }
        return ordenRepositorio.findByVehiculoIdOrderByFechaIngresoDesc(vehiculoId)
                .stream().map(Mapeador::ordenADto).toList();
    }

    @Transactional
    public OrdenResponse crear(OrdenRequest solicitud) {
        Vehiculo vehiculo = vehiculoRepositorio.findById(solicitud.vehiculoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El vehículo no existe"));
        Mecanico mecanico = mecanicoRepositorio.findById(solicitud.mecanicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El mecánico no existe"));

        if (!mecanico.isActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El mecánico seleccionado no está activo");
        }
        if (ordenRepositorio.existsByVehiculoIdAndEstadoNot(vehiculo.getId(), EstadoOrden.ENTREGADO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El vehículo " + vehiculo.getPlaca() + " ya tiene una orden de servicio abierta");
        }

        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setMecanico(mecanico);
        orden.setDescripcion(solicitud.descripcion().trim());
        orden.setFechaEstimadaEntrega(solicitud.fechaEstimadaEntrega());
        orden.setFechaIngreso(LocalDateTime.now());
        orden.setEstado(EstadoOrden.PENDIENTE);
        return Mapeador.ordenADto(ordenRepositorio.save(orden));
    }

    @Transactional
    public OrdenResponse cambiarEstado(Long id, EstadoOrden nuevoEstado) {
        Orden orden = buscar(id);
        EstadoOrden actual = orden.getEstado();
        if (!actual.puedePasarA(nuevoEstado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede pasar de " + actual + " a " + nuevoEstado
                            + ". Solo se permite avanzar al estado siguiente");
        }
        orden.setEstado(nuevoEstado);
        return Mapeador.ordenADto(ordenRepositorio.save(orden));
    }

    @Transactional
    public OrdenResponse agregarRepuesto(Long id, RepuestoRequest solicitud) {
        Orden orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.EN_DIAGNOSTICO && orden.getEstado() != EstadoOrden.EN_REPARACION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se pueden registrar repuestos en órdenes EN_DIAGNOSTICO o EN_REPARACION");
        }
        orden.agregarRepuesto(new DetalleRepuesto(solicitud.nombre().trim(), solicitud.cantidad(),
                solicitud.precioUnitario()));
        return Mapeador.ordenADto(ordenRepositorio.save(orden));
    }

    private Orden buscar(Long id) {
        return ordenRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La orden de servicio no existe"));
    }
}
