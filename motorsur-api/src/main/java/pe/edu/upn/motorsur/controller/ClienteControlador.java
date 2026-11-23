package pe.edu.upn.motorsur.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upn.motorsur.dto.ClienteRequest;
import pe.edu.upn.motorsur.dto.ClienteResponse;
import pe.edu.upn.motorsur.dto.VehiculoResponse;
import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.seguridad.SesionFalsa;
import pe.edu.upn.motorsur.service.ClienteServicio;
import pe.edu.upn.motorsur.service.VehiculoServicio;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "http://localhost:4200")
public class ClienteControlador {

    private final ClienteServicio clienteServicio;
    private final VehiculoServicio vehiculoServicio;
    private final SesionFalsa sesion;

    public ClienteControlador(ClienteServicio clienteServicio, VehiculoServicio vehiculoServicio,
                              SesionFalsa sesion) {
        this.clienteServicio = clienteServicio;
        this.vehiculoServicio = vehiculoServicio;
        this.sesion = sesion;
    }

    @GetMapping
    public List<ClienteResponse> listar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion) {
        sesion.exigir(autorizacion);
        return clienteServicio.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse obtenerPorId(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigir(autorizacion);
        return clienteServicio.obtenerPorId(id);
    }

    @GetMapping("/{id}/vehiculos")
    public List<VehiculoResponse> vehiculosDelCliente(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigir(autorizacion);
        return vehiculoServicio.listarPorCliente(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse crear(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @Valid @RequestBody ClienteRequest solicitud) {
        sesion.exigirRol(autorizacion, Rol.ADMIN, Rol.RECEPCIONISTA);
        return clienteServicio.crear(solicitud);
    }

    @PutMapping("/{id}")
    public ClienteResponse actualizar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id,
            @Valid @RequestBody ClienteRequest solicitud) {
        sesion.exigirRol(autorizacion, Rol.ADMIN, Rol.RECEPCIONISTA);
        return clienteServicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            @RequestHeader(name = "Authorization", required = false) String autorizacion,
            @PathVariable("id") Long id) {
        sesion.exigirRol(autorizacion, Rol.ADMIN);
        clienteServicio.eliminar(id);
    }
}
