package ec.edu.itsqmet.gestionrestaurante.config;

import ec.edu.itsqmet.gestionrestaurante.model.Cliente;
import ec.edu.itsqmet.gestionrestaurante.model.Producto;
import ec.edu.itsqmet.gestionrestaurante.model.Proveedor;
import ec.edu.itsqmet.gestionrestaurante.model.Venta;
import ec.edu.itsqmet.gestionrestaurante.repository.ClienteRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.ProductoRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.ProveedorRepository;
import ec.edu.itsqmet.gestionrestaurante.service.VentaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carga datos de ejemplo al iniciar la aplicacion, solo si la base esta vacia.
 * Se activa o desactiva con la propiedad app.datos-iniciales en application.properties.
 */
@Component
public class CargaDatosIniciales implements CommandLineRunner {

    private final ProveedorRepository proveedorRepositorio;
    private final ProductoRepository productoRepositorio;
    private final ClienteRepository clienteRepositorio;
    private final VentaService ventaService;

    @Value("${app.datos-iniciales:true}")
    private boolean cargarDatos;

    public CargaDatosIniciales(ProveedorRepository proveedorRepositorio, ProductoRepository productoRepositorio,
                               ClienteRepository clienteRepositorio, VentaService ventaService) {
        this.proveedorRepositorio = proveedorRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.ventaService = ventaService;
    }

    @Override
    public void run(String... args) {
        if (!cargarDatos || proveedorRepositorio.count() > 0) {
            return;
        }
        System.out.println(">>> Cargando datos iniciales...");


        Proveedor alimentos = proveedorRepositorio.save(proveedor("1790012345001",
                "Distribuidora de Alimentos La Despensa S.A.", "Jorge Salazar", "022345678",
                "ventas@ladespensa.com", "Av. 6 de Diciembre, Quito"));
        Proveedor bebidas = proveedorRepositorio.save(proveedor("0991234567001",
                "Bebidas y Lácteos Andinos Cía. Ltda.", "María Cevallos", "0998765432",
                "pedidos@andinos.com", "Av. 9 de Octubre, Guayaquil"));


        Producto encebollado = productoRepositorio.save(producto("PLT-001", "Encebollado",
                "Pescado albacora, cebolla encurtida y yuca", "Plato fuerte", "4.50", 30, alimentos));
        Producto seco = productoRepositorio.save(producto("PLT-002", "Seco de pollo",
                "Arroz, pollo guisado y maduro frito", "Plato fuerte", "5.25", 25, alimentos));
        Producto empanadas = productoRepositorio.save(producto("ENT-001", "Empanadas de viento",
                "Tres unidades con queso", "Entrada", "2.75", 40, alimentos));
        Producto jugo = productoRepositorio.save(producto("BEB-001", "Jugo de naranjilla",
                "Vaso de 350 ml", "Bebida", "1.50", 50, bebidas));
        Producto helado = productoRepositorio.save(producto("POS-001", "Helado de paila",
                "Dos bolas con topping de frutas", "Postre", "2.25", 20, bebidas));


        Cliente ana = clienteRepositorio.save(cliente("1712345675", "Ana María", "Pérez Ruiz",
                "ana.perez@correo.com", "0987654321", "Av. Amazonas y Colón, Quito"));
        Cliente carlos = clienteRepositorio.save(cliente("1723456789", "Carlos Andrés", "Gómez Vera",
                "carlos.gomez@correo.com", "0991234567", "La Carolina, Quito"));
        Cliente lucia = clienteRepositorio.save(cliente("1709876543", "Lucía Fernanda", "Torres Mena",
                "lucia.torres@correo.com", "0976543210", "Cumbayá, Quito"));


        Venta v1 = ventaService.guardar(venta("001-001-000000001", LocalDate.now().minusDays(10), ana, "Tarjeta"));
        ventaService.agregarDetalle(v1.getId(), encebollado.getId(), 2);
        ventaService.agregarDetalle(v1.getId(), jugo.getId(), 2);

        Venta v2 = ventaService.guardar(venta("001-001-000000002", LocalDate.now().minusDays(5), carlos, "Efectivo"));
        ventaService.agregarDetalle(v2.getId(), seco.getId(), 2);
        ventaService.agregarDetalle(v2.getId(), empanadas.getId(), 1);

        Venta v3 = ventaService.guardar(venta("001-001-000000003", LocalDate.now().minusDays(1), ana, "Transferencia"));
        ventaService.agregarDetalle(v3.getId(), helado.getId(), 2);

        Venta v4 = ventaService.guardar(venta("001-001-000000004", LocalDate.now(), lucia, "Efectivo"));
        ventaService.agregarDetalle(v4.getId(), jugo.getId(), 3);
        ventaService.agregarDetalle(v4.getId(), encebollado.getId(), 1);

        System.out.println(">>> Datos iniciales cargados correctamente");
    }


    private Proveedor proveedor(String ruc, String razon, String contacto, String tel, String email, String dir) {
        Proveedor p = new Proveedor();
        p.setRuc(ruc); p.setRazonSocial(razon); p.setContacto(contacto);
        p.setTelefono(tel); p.setEmail(email); p.setDireccion(dir);
        return p;
    }

    private Producto producto(String codigo, String nombre, String desc, String cat,
                              String precio, int stock, Proveedor proveedor) {
        Producto p = new Producto();
        p.setCodigo(codigo); p.setNombre(nombre); p.setDescripcion(desc); p.setCategoria(cat);
        p.setPrecio(new BigDecimal(precio)); p.setStock(stock); p.setActivo(true);
        p.setProveedor(proveedor);
        return p;
    }

    private Cliente cliente(String cedula, String nombres, String apellidos, String email, String tel, String dir) {
        Cliente c = new Cliente();
        c.setCedula(cedula); c.setNombres(nombres); c.setApellidos(apellidos);
        c.setEmail(email); c.setTelefono(tel); c.setDireccion(dir);
        return c;
    }

    private Venta venta(String factura, LocalDate fecha, Cliente cliente, String pago) {
        Venta v = new Venta();
        v.setNumeroFactura(factura); v.setFecha(fecha); v.setCliente(cliente); v.setMetodoPago(pago);
        return v;
    }
}
