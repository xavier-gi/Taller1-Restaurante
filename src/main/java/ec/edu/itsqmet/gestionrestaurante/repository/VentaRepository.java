package ec.edu.itsqmet.gestionrestaurante.repository;

import ec.edu.itsqmet.gestionrestaurante.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    Optional<Venta> findByNumeroFactura(String numeroFactura);

    List<Venta> findAllByOrderByFechaDescIdDesc();


    List<Venta> findByNumeroFacturaContainingOrClienteApellidosContainingIgnoreCaseOrClienteCedulaContaining(
            String numeroFactura, String apellidos, String cedula);


    List<Venta> findByFechaBetweenOrderByFechaAscIdAsc(LocalDate desde, LocalDate hasta);

    boolean existsByClienteId(Long clienteId);
}
