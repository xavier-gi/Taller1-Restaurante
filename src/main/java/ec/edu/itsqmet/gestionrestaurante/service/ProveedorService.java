package ec.edu.itsqmet.gestionrestaurante.service;

import ec.edu.itsqmet.gestionrestaurante.model.Proveedor;
import ec.edu.itsqmet.gestionrestaurante.repository.ProductoRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.ProveedorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    private final ProveedorRepository repositorio;
    private final ProductoRepository productoRepositorio;

    public ProveedorService(ProveedorRepository repositorio, ProductoRepository productoRepositorio) {
        this.repositorio = repositorio;
        this.productoRepositorio = productoRepositorio;
    }


    public List<Proveedor> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("razonSocial"));
        }
        return repositorio.findByRucContainingOrRazonSocialContainingIgnoreCase(filtro, filtro);
    }

    public Optional<Proveedor> buscarPorId(Long id) {
        return repositorio.findById(id);
    }


    public Proveedor guardar(Proveedor proveedor) {
        return repositorio.save(proveedor);
    }


    public void eliminar(Long id) {
        if (productoRepositorio.existsByProveedorId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: el proveedor tiene productos registrados");
        }
        repositorio.deleteById(id);
    }


    public boolean rucDuplicado(Proveedor proveedor) {
        return repositorio.findByRuc(proveedor.getRuc())
                .filter(existente -> !existente.getId().equals(proveedor.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}
