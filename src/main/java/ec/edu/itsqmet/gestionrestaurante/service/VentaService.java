package ec.edu.itsqmet.gestionrestaurante.service;

import ec.edu.itsqmet.gestionrestaurante.model.DetalleVenta;
import ec.edu.itsqmet.gestionrestaurante.model.Producto;
import ec.edu.itsqmet.gestionrestaurante.model.Venta;
import ec.edu.itsqmet.gestionrestaurante.repository.ProductoRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VentaService {

    private final VentaRepository repositorio;
    private final ProductoRepository productoRepositorio;

    public VentaService(VentaRepository repositorio, ProductoRepository productoRepositorio) {
        this.repositorio = repositorio;
        this.productoRepositorio = productoRepositorio;
    }


    @Transactional(readOnly = true)
    public List<Venta> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAllByOrderByFechaDescIdDesc();
        }
        return repositorio
                .findByNumeroFacturaContainingOrClienteApellidosContainingIgnoreCaseOrClienteCedulaContaining(
                        filtro, filtro, filtro);
    }

    @Transactional(readOnly = true)
    public List<Venta> listarPorFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            return repositorio.findAllByOrderByFechaDescIdDesc();
        }
        return repositorio.findByFechaBetweenOrderByFechaAscIdAsc(desde, hasta);
    }

    @Transactional(readOnly = true)
    public Optional<Venta> buscarPorId(Long id) {
        return repositorio.findById(id);
    }


    public Venta guardar(Venta datos) {
        if (datos.getId() == null) {
            datos.recalcularTotal();
            return repositorio.save(datos);
        }

        Venta venta = obtener(datos.getId());
        venta.setNumeroFactura(datos.getNumeroFactura());
        venta.setFecha(datos.getFecha());
        venta.setCliente(datos.getCliente());
        venta.setMetodoPago(datos.getMetodoPago());
        return repositorio.save(venta);
    }


    public void agregarDetalle(Long ventaId, Long productoId, Integer cantidad) {
        if (productoId == null) {
            throw new ReglaNegocioException("Seleccione un producto");
        }
        if (cantidad == null || cantidad < 1) {
            throw new ReglaNegocioException("La cantidad debe ser al menos 1");
        }
        Venta venta = obtener(ventaId);
        Producto producto = productoRepositorio.findById(productoId)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado"));

        if (!producto.isActivo()) {
            throw new ReglaNegocioException("El producto " + producto.getNombre() + " está inactivo");
        }
        if (producto.getStock() < cantidad) {
            throw new ReglaNegocioException("Stock insuficiente de " + producto.getNombre()
                    + ". Disponible: " + producto.getStock());
        }


        Optional<DetalleVenta> existente = venta.getDetalles().stream()
                .filter(d -> d.getProducto().getId().equals(productoId))
                .findFirst();
        if (existente.isPresent()) {
            DetalleVenta detalle = existente.get();
            detalle.setCantidad(detalle.getCantidad() + cantidad);
            detalle.calcularSubtotal();
        } else {
            venta.agregarDetalle(new DetalleVenta(producto, cantidad, producto.getPrecio()));
        }

        producto.setStock(producto.getStock() - cantidad);
        venta.recalcularTotal();

    }


    public void quitarDetalle(Long ventaId, Long detalleId) {
        Venta venta = obtener(ventaId);
        DetalleVenta detalle = venta.getDetalles().stream()
                .filter(d -> d.getId().equals(detalleId))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("Detalle no encontrado"));

        Producto producto = detalle.getProducto();
        producto.setStock(producto.getStock() + detalle.getCantidad());
        venta.quitarDetalle(detalle);
        venta.recalcularTotal();
    }


    public void eliminar(Long id) {
        Venta venta = obtener(id);
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
        repositorio.delete(venta);
    }

    @Transactional(readOnly = true)
    public boolean numeroFacturaDuplicado(Venta venta) {
        return repositorio.findByNumeroFactura(venta.getNumeroFactura())
                .filter(existente -> !existente.getId().equals(venta.getId()))
                .isPresent();
    }

    @Transactional(readOnly = true)
    public long contar() {
        return repositorio.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalVendido() {
        return repositorio.findAll().stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Venta obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Venta no encontrada"));
    }
}
