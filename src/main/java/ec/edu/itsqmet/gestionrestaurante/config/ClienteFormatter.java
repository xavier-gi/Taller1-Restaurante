package ec.edu.itsqmet.gestionrestaurante.config;

import ec.edu.itsqmet.gestionrestaurante.model.Cliente;
import ec.edu.itsqmet.gestionrestaurante.repository.ClienteRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Convierte entre el id que envia un <select> (texto) y el objeto Cliente.
 * Spring Boot registra automaticamente los beans Formatter, de modo que en
 * Thymeleaf basta con th:field="*{cliente}" y th:value="${x.id}".
 */
@Component
public class ClienteFormatter implements Formatter<Cliente> {

    private final ClienteRepository repositorio;

    public ClienteFormatter(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }


    @Override
    public Cliente parse(String id, Locale locale) {
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }


    @Override
    public String print(Cliente cliente, Locale locale) {
        return cliente.getId() == null ? "" : cliente.getId().toString();
    }
}
