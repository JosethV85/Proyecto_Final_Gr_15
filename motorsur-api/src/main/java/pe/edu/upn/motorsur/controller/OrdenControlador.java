package pe.edu.upn.motorsur.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upn.motorsur.dto.EstadoRequest;
import pe.edu.upn.motorsur.dto.OrdenRequest;
import pe.edu.upn.motorsur.dto.OrdenResponse;
import pe.edu.upn.motorsur.dto.RepuestoRequest;
import pe.edu.upn.motorsur.model.EstadoOrden;
import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.seguridad.SesionFalsa;
import pe.edu.upn.motorsur.service.OrdenServicio;

@RestController
@RequestMapping("/api/ordenes")
@CrossOrigin(origins = "http://localhost:4200")
public class OrdenControlador {

    private final OrdenServicio ordenServicio;
    private final SesionFalsa sesion;

    public OrdenControlador(OrdenServicio ordenServicio, SesionFalsa sesion) {
        this.ordenServicio = ordenServicio;
        this.sesion = sesion;
    }

    @GetMapping
    public List<OrdenResponse> listar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @RequestParam(name = "estado", required = false) EstadoOrden estado,
            @RequestParam(name = "placa", required = false) String placa,
            @RequestParam(name = "mecanicoId", required = false) Long mecanicoId) {
        sesion.exigir(autorizacion);
        return ordenServicio.listar(estado, placa, mecanicoId);
    }

    @GetMapping("/resumen")
    public Map<String, Long> resumen(
            @RequestHeader(name = "Authorization", required = false) String autorizacion) {
        sesion.exigir(autorizacion);
        return ordenServicio.resumenPorEstado();
    }

    @GetMapping("/{id}")
    public OrdenResponse obtenerPorId(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigir(autorizacion);
        return ordenServicio.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenResponse crear(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @Valid @RequestBody OrdenRequest solicitud) {
        sesion.exigirRol(autorizacion, Rol.ADMIN, Rol.RECEPCIONISTA);
        return ordenServicio.crear(solicitud);
    }

    @PatchMapping("/{id}/estado")
    public OrdenResponse cambiarEstado(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id,
            @Valid @RequestBody EstadoRequest solicitud) {
        sesion.exigir(autorizacion);
        return ordenServicio.cambiarEstado(id, solicitud.estado());
    }

    @PostMapping("/{id}/repuestos")
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenResponse agregarRepuesto(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id,
            @Valid @RequestBody RepuestoRequest solicitud) {
        sesion.exigir(autorizacion);
        return ordenServicio.agregarRepuesto(id, solicitud);
    }
}
