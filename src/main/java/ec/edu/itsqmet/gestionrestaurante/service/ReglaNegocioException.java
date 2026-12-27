package ec.edu.itsqmet.gestionrestaurante.service;

/**
 * Excepcion para reglas de negocio que no se cumplen
 * (por ejemplo, eliminar un cliente que tiene ventas o vender sin stock).
 * El controlador la captura y muestra el mensaje al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
