package pe.edu.upn.motorsur.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.motorsur.model.Mecanico;

public interface MecanicoRepositorio extends JpaRepository<Mecanico, Long> {

    List<Mecanico> findByActivoTrueOrderByNombresAsc();
}
