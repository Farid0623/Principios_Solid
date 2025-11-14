package servicio;

import modelo.Prestamo;

/**
 * Implementación de notificaciones por consola
 * Se puede extender o reemplazar fácilmente (Open/Closed Principle)
 */
public class NotificacionConsola implements INotificacionService {
    @Override
    public void notificarPrestamo(Prestamo prestamo) {
        System.out.println("=== NOTIFICACIÓN DE PRÉSTAMO ===");
        System.out.println("Usuario: " + prestamo.getUsuario().getNombre());
        System.out.println("Libro: " + prestamo.getLibro().getTitulo());
        System.out.println("Fecha: " + prestamo.getFechaPrestamo());
        System.out.println("================================\n");
    }

    @Override
    public void notificarDevolucion(Prestamo prestamo) {
        System.out.println("=== NOTIFICACIÓN DE DEVOLUCIÓN ===");
        System.out.println("Usuario: " + prestamo.getUsuario().getNombre());
        System.out.println("Libro: " + prestamo.getLibro().getTitulo());
        System.out.println("Fecha de devolución: " + prestamo.getFechaDevolucion());
        System.out.println("===================================\n");
    }
}

