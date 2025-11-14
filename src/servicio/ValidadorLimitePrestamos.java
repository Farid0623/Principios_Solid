package servicio;

import modelo.Libro;
import modelo.Prestamo;
import modelo.Usuario;
import repositorio.RepositorioPrestamos;

import java.util.List;

/**
 * Valida que el usuario no exceda el límite de préstamos
 * Aplica el principio de Single Responsibility
 */
public class ValidadorLimitePrestamos implements IValidadorPrestamo {
    private static final int LIMITE_PRESTAMOS = 3;
    private final RepositorioPrestamos repositorioPrestamos;
    private String mensajeError;

    public ValidadorLimitePrestamos(RepositorioPrestamos repositorioPrestamos) {
        this.repositorioPrestamos = repositorioPrestamos;
    }

    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        List<Prestamo> prestamosActivos = repositorioPrestamos.buscarActivosPorUsuario(usuario);
        if (prestamosActivos.size() >= LIMITE_PRESTAMOS) {
            mensajeError = String.format("El usuario ha alcanzado el límite de %d préstamos activos", LIMITE_PRESTAMOS);
            return false;
        }
        return true;
    }

    @Override
    public String obtenerMensajeError() {
        return mensajeError;
    }
}

