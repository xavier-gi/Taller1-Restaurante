package ec.edu.itsqmet.gestionrestaurante.service;

import ec.edu.itsqmet.gestionrestaurante.model.Cliente;
import ec.edu.itsqmet.gestionrestaurante.model.DetalleVenta;
import ec.edu.itsqmet.gestionrestaurante.model.Producto;
import ec.edu.itsqmet.gestionrestaurante.model.Proveedor;
import ec.edu.itsqmet.gestionrestaurante.model.Venta;
import ec.edu.itsqmet.gestionrestaurante.repository.ClienteRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.ProductoRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.ProveedorRepository;
import ec.edu.itsqmet.gestionrestaurante.repository.VentaRepository;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Genera los reportes PDF con la libreria OpenPDF.
 * readOnly = true: solo consulta, y permite recorrer las relaciones LAZY
 * (cliente, proveedor, detalles) mientras se arma el documento.
 */
@Service
@Transactional(readOnly = true)
public class ReportePdfService {

    private static final Color PRIMARIO = new Color(140, 47, 27);
    private static final Color GRIS = new Color(243, 240, 236);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA, 16, Font.BOLD, PRIMARIO);
    private static final Font SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font CABECERA = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ClienteRepository clienteRepositorio;
    private final ProveedorRepository proveedorRepositorio;
    private final ProductoRepository productoRepositorio;
    private final VentaRepository ventaRepositorio;

    public ReportePdfService(ClienteRepository clienteRepositorio, ProveedorRepository proveedorRepositorio,
                             ProductoRepository productoRepositorio, VentaRepository ventaRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
        this.proveedorRepositorio = proveedorRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.ventaRepositorio = ventaRepositorio;
    }


    public byte[] reporteClientes() {
        List<Cliente> clientes = clienteRepositorio.findAll(Sort.by("apellidos"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de clientes",
                    "Listado general de clientes registrados");
            PdfPTable tabla = tabla(new float[]{2.2f, 4.5f, 4.5f, 2.3f, 1.5f},
                    "Cédula", "Cliente", "Correo", "Teléfono", "Compras");
            for (Cliente c : clientes) {
                celda(tabla, c.getCedula(), Element.ALIGN_LEFT);
                celda(tabla, c.getApellidos() + " " + c.getNombres(), Element.ALIGN_LEFT);
                celda(tabla, c.getEmail(), Element.ALIGN_LEFT);
                celda(tabla, c.getTelefono(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(c.getVentas().size()), Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Total de clientes: " + clientes.size()));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de clientes", e);
        }
        return salida.toByteArray();
    }


    public byte[] reporteProveedores() {
        List<Proveedor> proveedores = proveedorRepositorio.findAll(Sort.by("razonSocial"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de proveedores",
                    "Proveedores y número de productos que abastecen");
            PdfPTable tabla = tabla(new float[]{2.8f, 5f, 3.2f, 2.2f, 1.8f},
                    "RUC", "Razón social", "Contacto", "Teléfono", "Productos");
            for (Proveedor p : proveedores) {
                celda(tabla, p.getRuc(), Element.ALIGN_LEFT);
                celda(tabla, p.getRazonSocial(), Element.ALIGN_LEFT);
                celda(tabla, p.getContacto(), Element.ALIGN_LEFT);
                celda(tabla, p.getTelefono(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(p.getProductos().size()), Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Total de proveedores: " + proveedores.size()));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de proveedores", e);
        }
        return salida.toByteArray();
    }


    public byte[] reporteInventario() {
        List<Producto> productos = productoRepositorio.findAll(Sort.by("nombre"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4.rotate(), "Reporte de inventario",
                    "Existencias, precios y valor del inventario por producto");
            PdfPTable tabla = tabla(new float[]{1.8f, 4.5f, 2.3f, 4.2f, 1.8f, 1.4f, 2.2f, 1.6f},
                    "Código", "Producto", "Categoría", "Proveedor", "Precio", "Stock", "Valor", "Estado");
            BigDecimal valorTotal = BigDecimal.ZERO;
            for (Producto p : productos) {
                BigDecimal valor = p.getPrecio().multiply(BigDecimal.valueOf(p.getStock()));
                valorTotal = valorTotal.add(valor);
                celda(tabla, p.getCodigo(), Element.ALIGN_LEFT);
                celda(tabla, p.getNombre(), Element.ALIGN_LEFT);
                celda(tabla, p.getCategoria(), Element.ALIGN_LEFT);
                celda(tabla, p.getProveedor().getRazonSocial(), Element.ALIGN_LEFT);
                celda(tabla, dinero(p.getPrecio()), Element.ALIGN_RIGHT);
                celda(tabla, String.valueOf(p.getStock()), Element.ALIGN_CENTER);
                celda(tabla, dinero(valor), Element.ALIGN_RIGHT);
                celda(tabla, p.isActivo() ? "Activo" : "Inactivo", Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Productos: " + productos.size()
                    + "    Valor total del inventario: " + dinero(valorTotal)));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de inventario", e);
        }
        return salida.toByteArray();
    }


    public byte[] reporteVentas(LocalDate desde, LocalDate hasta) {
        boolean conRango = desde != null && hasta != null;
        List<Venta> ventas = conRango
                ? ventaRepositorio.findByFechaBetweenOrderByFechaAscIdAsc(desde, hasta)
                : ventaRepositorio.findAllByOrderByFechaDescIdDesc();
        String periodo = conRango
                ? "Período: del " + desde.format(FECHA) + " al " + hasta.format(FECHA)
                : "Período: todas las ventas registradas";
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de ventas", periodo);
            PdfPTable tabla = tabla(new float[]{3.2f, 2f, 5f, 1.6f, 2.4f, 2.2f},
                    "Factura", "Fecha", "Cliente", "Artículos", "Pago", "Total");
            BigDecimal total = BigDecimal.ZERO;
            for (Venta v : ventas) {
                total = total.add(v.getTotal());
                celda(tabla, v.getNumeroFactura(), Element.ALIGN_LEFT);
                celda(tabla, v.getFecha().format(FECHA), Element.ALIGN_CENTER);
                celda(tabla, v.getCliente().getNombreCompleto(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(v.getCantidadArticulos()), Element.ALIGN_CENTER);
                celda(tabla, v.getMetodoPago(), Element.ALIGN_LEFT);
                celda(tabla, dinero(v.getTotal()), Element.ALIGN_RIGHT);
            }
            documento.add(tabla);
            documento.add(resumen("Número de ventas: " + ventas.size() + "    Total vendido: " + dinero(total)));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de ventas", e);
        }
        return salida.toByteArray();
    }


    public byte[] comprobanteVenta(Long ventaId) {
        Venta venta = ventaRepositorio.findById(ventaId)
                .orElseThrow(() -> new ReglaNegocioException("Venta no encontrada"));
        Cliente cliente = venta.getCliente();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Comprobante de venta",
                    "Factura N.º " + venta.getNumeroFactura());


            PdfPTable datos = new PdfPTable(new float[]{1.3f, 3f, 1.3f, 2.4f});
            datos.setWidthPercentage(100);
            dato(datos, "Cliente:", cliente.getNombreCompleto());
            dato(datos, "Fecha:", venta.getFecha().format(FECHA));
            dato(datos, "Cédula:", cliente.getCedula());
            dato(datos, "Pago:", venta.getMetodoPago());
            dato(datos, "Correo:", cliente.getEmail());
            dato(datos, "Teléfono:", cliente.getTelefono());
            documento.add(datos);

            PdfPTable tabla = tabla(new float[]{1.8f, 5.5f, 1.4f, 2f, 2.2f},
                    "Código", "Producto", "Cant.", "P. unitario", "Subtotal");
            for (DetalleVenta d : venta.getDetalles()) {
                celda(tabla, d.getProducto().getCodigo(), Element.ALIGN_LEFT);
                celda(tabla, d.getProducto().getNombre(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(d.getCantidad()), Element.ALIGN_CENTER);
                celda(tabla, dinero(d.getPrecioUnitario()), Element.ALIGN_RIGHT);
                celda(tabla, dinero(d.getSubtotal()), Element.ALIGN_RIGHT);
            }
            documento.add(tabla);
            documento.add(resumen("TOTAL A PAGAR: " + dinero(venta.getTotal())));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el comprobante", e);
        }
        return salida.toByteArray();
    }


    private Document abrir(ByteArrayOutputStream salida, Rectangle tamano,
                           String titulo, String subtitulo) throws Exception {
        Document documento = new Document(tamano, 36, 36, 40, 50);
        PdfWriter writer = PdfWriter.getInstance(documento, salida);
        writer.setPageEvent(new PiePagina());   // numero de pagina en cada hoja
        documento.open();

        Paragraph empresa = new Paragraph("RESTAURANTE · SISTEMA DE GESTIÓN", SUBTITULO);
        documento.add(empresa);
        Paragraph pTitulo = new Paragraph(titulo, TITULO);
        pTitulo.setSpacingBefore(4);
        documento.add(pTitulo);
        documento.add(new Paragraph(subtitulo, SUBTITULO));
        Paragraph generado = new Paragraph("Generado: " + LocalDateTime.now().format(FECHA_HORA), SUBTITULO);
        generado.setSpacingAfter(12);
        documento.add(generado);
        return documento;
    }

    private PdfPTable tabla(float[] anchos, String... encabezados) {
        PdfPTable tabla = new PdfPTable(anchos);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(8);
        tabla.setHeaderRows(1);
        for (String texto : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(texto, CABECERA));
            celda.setBackgroundColor(PRIMARIO);
            celda.setPadding(5);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }
        return tabla;
    }

    private void celda(PdfPTable tabla, String texto, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto == null ? "" : texto, NORMAL));
        celda.setPadding(4);
        celda.setHorizontalAlignment(alineacion);
        celda.setBorderColor(new Color(214, 204, 196));
        tabla.addCell(celda);
    }

    private void dato(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell e = new PdfPCell(new Phrase(etiqueta, NEGRITA));
        PdfPCell v = new PdfPCell(new Phrase(valor == null ? "" : valor, NORMAL));
        e.setBorder(Rectangle.NO_BORDER);
        v.setBorder(Rectangle.NO_BORDER);
        e.setBackgroundColor(GRIS);
        e.setPadding(4);
        v.setPadding(4);
        tabla.addCell(e);
        tabla.addCell(v);
    }

    private Paragraph resumen(String texto) {
        Paragraph p = new Paragraph(texto, NEGRITA);
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingBefore(10);
        return p;
    }

    private String dinero(BigDecimal valor) {
        return "$ " + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** Evento que escribe "Pagina N" al pie de cada hoja. */
    private static class PiePagina extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Phrase texto = new Phrase("Página " + writer.getPageNumber(), SUBTITULO);
            float x = (document.left() + document.right()) / 2;
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER,
                    texto, x, document.bottom() - 20, 0);
        }
    }
}
