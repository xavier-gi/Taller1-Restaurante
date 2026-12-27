package ec.edu.itsqmet.gestionrestaurante.repository;

import ec.edu.itsqmet.gestionrestaurante.model.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {


    boolean existsByProductoId(Long productoId);
}
