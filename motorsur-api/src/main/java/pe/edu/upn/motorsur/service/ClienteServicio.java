package pe.edu.upn.motorsur.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upn.motorsur.dto.ClienteRequest;
import pe.edu.upn.motorsur.dto.ClienteResponse;
import pe.edu.upn.motorsur.mapper.Mapeador;
import pe.edu.upn.motorsur.model.Cliente;
import pe.edu.upn.motorsur.repository.ClienteRepositorio;
import pe.edu.upn.motorsur.repository.VehiculoRepositorio;

@Service
public class ClienteServicio {

    private final ClienteRepositorio clienteRepositorio;
    private final VehiculoRepositorio vehiculoRepositorio;

    public ClienteServicio(ClienteRepositorio clienteRepositorio, VehiculoRepositorio vehiculoRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
        this.vehiculoRepositorio = vehiculoRepositorio;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepositorio.findAll().stream().map(Mapeador::clienteADto).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorId(Long id) {
        return Mapeador.clienteADto(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest solicitud) {
        if (clienteRepositorio.existsByDni(solicitud.dni())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con el DNI " + solicitud.dni());
        }
        Cliente cliente = new Cliente();
        copiarDatos(cliente, solicitud);
        return Mapeador.clienteADto(clienteRepositorio.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest solicitud) {
        Cliente cliente = buscar(id);
        if (clienteRepositorio.existsByDniAndIdNot(solicitud.dni(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro cliente con el DNI " + solicitud.dni());
        }
        copiarDatos(cliente, solicitud);
        return Mapeador.clienteADto(clienteRepositorio.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        if (!vehiculoRepositorio.findByClienteId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un cliente que tiene vehículos registrados");
        }
        clienteRepositorio.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El cliente no existe"));
    }

    private void copiarDatos(Cliente cliente, ClienteRequest solicitud) {
        cliente.setNombres(solicitud.nombres().trim());
        cliente.setDni(solicitud.dni());
        cliente.setTelefono(solicitud.telefono());
        String correo = solicitud.correo();
        cliente.setCorreo(correo == null || correo.isBlank() ? null : correo.trim());
    }
}
