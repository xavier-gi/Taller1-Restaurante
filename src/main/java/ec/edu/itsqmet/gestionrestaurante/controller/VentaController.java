package ec.edu.itsqmet.gestionrestaurante.controller;

import ec.edu.itsqmet.gestionrestaurante.model.Cliente;
import ec.edu.itsqmet.gestionrestaurante.model.Venta;
import ec.edu.itsqmet.gestionrestaurante.service.ClienteService;
import ec.edu.itsqmet.gestionrestaurante.service.ProductoService;
import ec.edu.itsqmet.gestionrestaurante.service.ReglaNegocioException;
import ec.edu.itsqmet.gestionrestaurante.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService servicio;
    private final ClienteService clienteService;
    private final ProductoService productoService;

    public VentaController(VentaService servicio, ClienteService clienteService, ProductoService productoService) {
        this.servicio = servicio;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }


    @ModelAttribute("clientes")
    public List<Cliente> clientes() {
        return clienteService.listar(null);
    }

    @ModelAttribute("metodosPago")
    public List<String> metodosPago() {
        return List.of("Efectivo", "Tarjeta", "Transferencia");
    }


    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("ventas", servicio.listar(q));
        model.addAttribute("q", q);
        return "ventas/lista";
    }


    @GetMapping("/{id:\\d+}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(venta -> {
                    model.addAttribute("venta", venta);
                    model.addAttribute("productos", productoService.listarActivos());
                    return "ventas/detalle";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Venta no encontrada");
                    return "redirect:/ventas";
                });
    }


    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Venta venta = new Venta();
        venta.setFecha(LocalDate.now());
        model.addAttribute("venta", venta);
        return "ventas/formulario";
    }


    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(venta -> {
                    model.addAttribute("venta", venta);
                    return "ventas/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Venta no encontrada");
                    return "redirect:/ventas";
                });
    }


    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("venta") Venta venta,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (servicio.numeroFacturaDuplicado(venta)) {
            resultado.rejectValue("numeroFactura", "duplicado", "Ya existe una venta con este número de factura");
        }
        if (resultado.hasErrors()) {
            return "ventas/formulario";
        }
        boolean esNueva = (venta.getId() == null);
        Venta guardada = servicio.guardar(venta);
        flash.addFlashAttribute("mensaje",
                esNueva ? "Venta creada. Ahora agregue los productos" : "Venta actualizada correctamente");
        return "redirect:/ventas/" + guardada.getId();
    }


    @PostMapping("/{id}/detalles")
    public String agregarDetalle(@PathVariable Long id,
                                 @RequestParam(required = false) Long productoId,
                                 @RequestParam(required = false) Integer cantidad,
                                 RedirectAttributes flash) {
        try {
            servicio.agregarDetalle(id, productoId, cantidad);
            flash.addFlashAttribute("mensaje", "Producto agregado a la venta");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }


    @PostMapping("/{id}/detalles/{detalleId}/eliminar")
    public String quitarDetalle(@PathVariable Long id, @PathVariable Long detalleId, RedirectAttributes flash) {
        try {
            servicio.quitarDetalle(id, detalleId);
            flash.addFlashAttribute("mensaje", "Producto quitado de la venta; el stock fue devuelto");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }


    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            servicio.eliminar(id);
            flash.addFlashAttribute("mensaje", "Venta eliminada; el stock de sus productos fue devuelto");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas";
    }
}
