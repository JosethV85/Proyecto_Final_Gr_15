package pe.edu.upn.motorsur.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.motorsur.model.Vehiculo;

public interface VehiculoRepositorio extends JpaRepository<Vehiculo, Long> {

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);

    List<Vehiculo> findByClienteId(Long clienteId);

    List<Vehiculo> findByPlacaContainingIgnoreCaseOrderByPlacaAsc(String placa);

    List<Vehiculo> findAllByOrderByPlacaAsc();
}
