package ec.edu.itsqmet.gestionrestaurante.config;

import ec.edu.itsqmet.gestionrestaurante.model.Proveedor;
import ec.edu.itsqmet.gestionrestaurante.repository.ProveedorRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Convierte entre el id que envia un <select> (texto) y el objeto Proveedor.
 * Spring Boot registra automaticamente los beans Formatter, de modo que en
 * Thymeleaf basta con th:field="*{proveedor}" y th:value="${x.id}".
 */
@Component
public class ProveedorFormatter implements Formatter<Proveedor> {

    private final ProveedorRepository repositorio;

    public ProveedorFormatter(ProveedorRepository repositorio) {
        this.repositorio = repositorio;
    }


    @Override
    public Proveedor parse(String id, Locale locale) {
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }


    @Override
    public String print(Proveedor proveedor, Locale locale) {
        return proveedor.getId() == null ? "" : proveedor.getId().toString();
    }
}
