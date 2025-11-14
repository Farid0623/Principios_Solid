package servicio;

import modelo.Libro;
import modelo.Usuario;

/**
 * Valida que el libro esté disponible
 * Aplica el principio de Single Responsibility
 */
public class ValidadorDisponibilidadLibro implements IValidadorPrestamo {
    private String mensajeError;

    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        if (!libro.isDisponible()) {
            mensajeError = "El libro no está disponible para préstamo";
            return false;
        }
        return true;
    }

    @Override
    public String obtenerMensajeError() {
        return mensajeError;
    }
}

