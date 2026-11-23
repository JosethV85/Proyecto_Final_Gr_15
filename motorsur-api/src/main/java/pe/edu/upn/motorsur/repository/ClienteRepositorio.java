package pe.edu.upn.motorsur.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.motorsur.model.Cliente;

public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {
    boolean existsByDni(String dni);

    boolean existsByDniAndIdNot(String dni, Long id);
}
