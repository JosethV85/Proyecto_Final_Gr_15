package pe.edu.upn.motorsur.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pe.edu.upn.motorsur.model.Cliente;
import pe.edu.upn.motorsur.model.DetalleRepuesto;
import pe.edu.upn.motorsur.model.EstadoOrden;
import pe.edu.upn.motorsur.model.Mecanico;
import pe.edu.upn.motorsur.model.Orden;
import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.model.Usuario;
import pe.edu.upn.motorsur.model.Vehiculo;
import pe.edu.upn.motorsur.repository.ClienteRepositorio;
import pe.edu.upn.motorsur.repository.MecanicoRepositorio;
import pe.edu.upn.motorsur.repository.OrdenRepositorio;
import pe.edu.upn.motorsur.repository.UsuarioRepositorio;
import pe.edu.upn.motorsur.repository.VehiculoRepositorio;

@Component
public class DatosPrueba implements CommandLineRunner {

    private final MecanicoRepositorio mecanicoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final VehiculoRepositorio vehiculoRepositorio;
    private final OrdenRepositorio ordenRepositorio;

    public DatosPrueba(MecanicoRepositorio mecanicoRepositorio, UsuarioRepositorio usuarioRepositorio,
                       ClienteRepositorio clienteRepositorio, VehiculoRepositorio vehiculoRepositorio,
                       OrdenRepositorio ordenRepositorio) {
        this.mecanicoRepositorio = mecanicoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.vehiculoRepositorio = vehiculoRepositorio;
        this.ordenRepositorio = ordenRepositorio;
    }

    @Override
    public void run(String... args) {
        if (mecanicoRepositorio.count() > 0) {
            return;
        }
        System.out.println("###### Cargando datos de prueba de MotorSur");

        Mecanico carlos = mecanicoRepositorio.save(new Mecanico(null, "Carlos Mendoza", true));
        Mecanico luis = mecanicoRepositorio.save(new Mecanico(null, "Luis Ramírez", true));
        mecanicoRepositorio.save(new Mecanico(null, "José Huamán", true));

        usuarioRepositorio.save(new Usuario(null, "Rosa Gutiérrez", "admin@motorsur.pe", "1234", Rol.ADMIN, null));
        usuarioRepositorio.save(new Usuario(null, "Lucía Ramos", "recepcion@motorsur.pe", "1234", Rol.RECEPCIONISTA, null));
        usuarioRepositorio.save(new Usuario(null, "Carlos Mendoza", "mecanico@motorsur.pe", "1234", Rol.MECANICO, carlos));

        Cliente juan = clienteRepositorio.save(
                new Cliente(null, "Juan Pérez Gómez", "45871236", "987654321", "juan.perez@correo.com"));
        Cliente maria = clienteRepositorio.save(
                new Cliente(null, "María Torres Salas", "40123456", "912345678", "maria.torres@correo.com"));

        Vehiculo yaris = vehiculoRepositorio.save(new Vehiculo(null, "ABC-123", "Toyota", "Yaris", 2018, juan));
        Vehiculo accent = vehiculoRepositorio.save(new Vehiculo(null, "XYZ-987", "Hyundai", "Accent", 2020, maria));
        Vehiculo rio = vehiculoRepositorio.save(new Vehiculo(null, "DEF-456", "Kia", "Rio", 2019, juan));

        crearOrden(yaris, carlos, "El auto vibra al frenar y se enciende la luz del motor",
                EstadoOrden.PENDIENTE, 0, 3);

        Orden enReparacion = crearOrden(accent, luis, "Cambio de pastillas de freno y revisión de suspensión delantera",
                EstadoOrden.EN_REPARACION, 1, 2);
        enReparacion.agregarRepuesto(new DetalleRepuesto("Pastillas de freno", 2, new BigDecimal("85.50")));
        ordenRepositorio.save(enReparacion);

        crearOrden(rio, carlos, "Mantenimiento preventivo de 20 000 km: aceite, filtros y afinamiento",
                EstadoOrden.TERMINADO, 3, 0);

        System.out.println("###### Datos de prueba cargados");
    }

    private Orden crearOrden(Vehiculo vehiculo, Mecanico mecanico, String descripcion, EstadoOrden estado,
                             int diasAtras, int diasParaEntrega) {
        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setMecanico(mecanico);
        orden.setDescripcion(descripcion);
        orden.setEstado(estado);
        orden.setFechaIngreso(LocalDateTime.now().minusDays(diasAtras));
        orden.setFechaEstimadaEntrega(LocalDate.now().plusDays(diasParaEntrega));
        return ordenRepositorio.save(orden);
    }
}
