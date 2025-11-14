package servicio;

import modelo.Libro;
import modelo.Usuario;

/**
 * Valida que el usuario esté activo
 * Aplica el principio de Single Responsibility
 */
public class ValidadorUsuarioActivo implements IValidadorPrestamo {
    private String mensajeError;

    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        if (!usuario.isActivo()) {
            mensajeError = "El usuario no está activo en el sistema";
            return false;
        }
        return true;
    }

    @Override
    public String obtenerMensajeError() {
        return mensajeError;
    }
}

