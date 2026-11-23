package pe.edu.upn.motorsur.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.upn.motorsur.model.EstadoOrden;
import pe.edu.upn.motorsur.model.Orden;

public interface OrdenRepositorio extends JpaRepository<Orden, Long> {

    boolean existsByVehiculoIdAndEstadoNot(Long vehiculoId, EstadoOrden estado);

    List<Orden> findAllByOrderByFechaIngresoDesc();

    List<Orden> findByVehiculoIdOrderByFechaIngresoDesc(Long vehiculoId);

    @Query("SELECT o.estado, COUNT(o) FROM Orden o GROUP BY o.estado")
    List<Object[]> contarPorEstado();
}
