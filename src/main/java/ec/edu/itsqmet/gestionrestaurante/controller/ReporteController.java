package ec.edu.itsqmet.gestionrestaurante.controller;

import ec.edu.itsqmet.gestionrestaurante.service.ReglaNegocioException;
import ec.edu.itsqmet.gestionrestaurante.service.ReportePdfService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReportePdfService reportes;

    public ReporteController(ReportePdfService reportes) {
        this.reportes = reportes;
    }


    @GetMapping
    public String inicio() {
        return "reportes/index";
    }

    @GetMapping("/clientes")
    public ResponseEntity<byte[]> clientes() {
        return pdf(reportes.reporteClientes(), "reporte-clientes.pdf");
    }

    @GetMapping("/proveedores")
    public ResponseEntity<byte[]> proveedores() {
        return pdf(reportes.reporteProveedores(), "reporte-proveedores.pdf");
    }

    @GetMapping("/inventario")
    public ResponseEntity<byte[]> inventario() {
        return pdf(reportes.reporteInventario(), "reporte-inventario.pdf");
    }


    @GetMapping("/ventas")
    public ResponseEntity<byte[]> ventas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return pdf(reportes.reporteVentas(desde, hasta), "reporte-ventas.pdf");
    }


    @GetMapping("/ventas/{id}/comprobante")
    public ResponseEntity<byte[]> comprobante(@PathVariable Long id) {
        try {
            return pdf(reportes.comprobanteVenta(id), "comprobante-venta-" + id + ".pdf");
        } catch (ReglaNegocioException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }


    private ResponseEntity<byte[]> pdf(byte[] contenido, String nombreArchivo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }
}
