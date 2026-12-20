package ec.edu.itsqmet.gestionrestaurante.controller;

import ec.edu.itsqmet.gestionrestaurante.service.ClienteService;
import ec.edu.itsqmet.gestionrestaurante.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final ClienteService clienteService;
    private final ProductoService productoService;

    public InicioController(ClienteService clienteService, ProductoService productoService) {
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    // Página principal con el resumen de cada módulo
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalClientes", clienteService.contar());
        model.addAttribute("totalProductos", productoService.contar());
        return "index";
    }
}
