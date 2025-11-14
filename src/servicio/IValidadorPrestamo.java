package servicio;

import modelo.Libro;
import modelo.Usuario;

/**
 * Interfaz para validadores de préstamo
 * Aplica el principio de Open/Closed (OCP) y Dependency Inversion (DIP)
 */
public interface IValidadorPrestamo {
    boolean puedePrestar(Usuario usuario, Libro libro);
    String obtenerMensajeError();
}

