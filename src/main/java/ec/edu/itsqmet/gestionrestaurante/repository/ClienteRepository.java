package ec.edu.itsqmet.gestionrestaurante.repository;

import ec.edu.itsqmet.gestionrestaurante.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Consulta derivada: Spring Data genera el SQL a partir del nombre del método
    Optional<Cliente> findByCedula(String cedula);

    List<Cliente> findByCedulaContainingOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(
            String cedula, String nombres, String apellidos);
}
