package pe.edu.upn.motorsur.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upn.motorsur.dto.OrdenResponse;
import pe.edu.upn.motorsur.dto.VehiculoRequest;
import pe.edu.upn.motorsur.dto.VehiculoResponse;
import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.seguridad.SesionFalsa;
import pe.edu.upn.motorsur.service.OrdenServicio;
import pe.edu.upn.motorsur.service.VehiculoServicio;

@RestController
@RequestMapping("/api/vehiculos")
@CrossOrigin(origins = "http://localhost:4200")
public class VehiculoControlador {

    private final VehiculoServicio vehiculoServicio;
    private final OrdenServicio ordenServicio;
    private final SesionFalsa sesion;

    public VehiculoControlador(VehiculoServicio vehiculoServicio, OrdenServicio ordenServicio,
                               SesionFalsa sesion) {
        this.vehiculoServicio = vehiculoServicio;
        this.ordenServicio = ordenServicio;
        this.sesion = sesion;
    }

    @GetMapping
    public List<VehiculoResponse> listar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @RequestParam(name = "placa", required = false) String placa) {
        sesion.exigir(autorizacion);
        return vehiculoServicio.listar(placa);
    }

    @GetMapping("/{id}")
    public VehiculoResponse obtenerPorId(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigir(autorizacion);
        return vehiculoServicio.obtenerPorId(id);
    }

    @GetMapping("/{id}/ordenes")
    public List<OrdenResponse> historial(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigir(autorizacion);
        return ordenServicio.historialPorVehiculo(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculoResponse crear(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @Valid @RequestBody VehiculoRequest solicitud) {
        sesion.exigirRol(autorizacion, Rol.ADMIN, Rol.RECEPCIONISTA);
        return vehiculoServicio.crear(solicitud);
    }

    @PutMapping("/{id}")
    public VehiculoResponse actualizar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id,
            @Valid @RequestBody VehiculoRequest solicitud) {
        sesion.exigirRol(autorizacion, Rol.ADMIN, Rol.RECEPCIONISTA);
        return vehiculoServicio.actualizar(id, solicitud);
    }
}
