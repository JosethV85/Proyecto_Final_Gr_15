package pe.edu.upn.motorsur.service;

import java.time.Year;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upn.motorsur.dto.VehiculoRequest;
import pe.edu.upn.motorsur.dto.VehiculoResponse;
import pe.edu.upn.motorsur.mapper.Mapeador;
import pe.edu.upn.motorsur.model.Cliente;
import pe.edu.upn.motorsur.model.Vehiculo;
import pe.edu.upn.motorsur.repository.ClienteRepositorio;
import pe.edu.upn.motorsur.repository.VehiculoRepositorio;

@Service
public class VehiculoServicio {

    private final VehiculoRepositorio vehiculoRepositorio;
    private final ClienteRepositorio clienteRepositorio;

    public VehiculoServicio(VehiculoRepositorio vehiculoRepositorio, ClienteRepositorio clienteRepositorio) {
        this.vehiculoRepositorio = vehiculoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar(String placa) {
        List<Vehiculo> vehiculos = (placa == null || placa.isBlank())
                ? vehiculoRepositorio.findAllByOrderByPlacaAsc()
                : vehiculoRepositorio.findByPlacaContainingIgnoreCaseOrderByPlacaAsc(placa.trim());
        return vehiculos.stream().map(Mapeador::vehiculoADto).toList();
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listarPorCliente(Long clienteId) {
        if (!clienteRepositorio.existsById(clienteId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El cliente no existe");
        }
        return vehiculoRepositorio.findByClienteId(clienteId).stream().map(Mapeador::vehiculoADto).toList();
    }

    @Transactional(readOnly = true)
    public VehiculoResponse obtenerPorId(Long id) {
        return Mapeador.vehiculoADto(buscar(id));
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest solicitud) {
        String placa = solicitud.placa().toUpperCase();
        validarAnio(solicitud.anio());
        if (vehiculoRepositorio.existsByPlaca(placa)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un vehículo con la placa " + placa);
        }
        Vehiculo vehiculo = new Vehiculo();
        copiarDatos(vehiculo, solicitud, placa);
        return Mapeador.vehiculoADto(vehiculoRepositorio.save(vehiculo));
    }

    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest solicitud) {
        Vehiculo vehiculo = buscar(id);
        String placa = solicitud.placa().toUpperCase();
        validarAnio(solicitud.anio());
        if (vehiculoRepositorio.existsByPlacaAndIdNot(placa, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro vehículo con la placa " + placa);
        }
        copiarDatos(vehiculo, solicitud, placa);
        return Mapeador.vehiculoADto(vehiculoRepositorio.save(vehiculo));
    }

    private Vehiculo buscar(Long id) {
        return vehiculoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El vehículo no existe"));
    }

    private void validarAnio(Integer anio) {
        if (anio > Year.now().getValue()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El año del vehículo no puede ser mayor al año actual");
        }
    }

    private void copiarDatos(Vehiculo vehiculo, VehiculoRequest solicitud, String placa) {
        Cliente cliente = clienteRepositorio.findById(solicitud.clienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El cliente no existe"));
        vehiculo.setPlaca(placa);
        vehiculo.setMarca(solicitud.marca().trim());
        vehiculo.setModelo(solicitud.modelo().trim());
        vehiculo.setAnio(solicitud.anio());
        vehiculo.setCliente(cliente);
    }
}
