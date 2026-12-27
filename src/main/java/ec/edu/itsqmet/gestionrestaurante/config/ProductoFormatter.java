package ec.edu.itsqmet.gestionrestaurante.config;

import ec.edu.itsqmet.gestionrestaurante.model.Producto;
import ec.edu.itsqmet.gestionrestaurante.repository.ProductoRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Convierte entre el id que envia un <select> (texto) y el objeto Producto.
 * Spring Boot registra automaticamente los beans Formatter, de modo que en
 * Thymeleaf basta con th:field="*{producto}" y th:value="${x.id}".
 */
@Component
public class ProductoFormatter implements Formatter<Producto> {

    private final ProductoRepository repositorio;

    public ProductoFormatter(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }


    @Override
    public Producto parse(String id, Locale locale) {
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }


    @Override
    public String print(Producto producto, Locale locale) {
        return producto.getId() == null ? "" : producto.getId().toString();
    }
}
