package servicio;

import modelo.Prestamo;
import modelo.Usuario;

/**
 * Interfaz para servicios de notificación
 * Aplica el principio de Dependency Inversion (DIP) y Interface Segregation (ISP)
 */
public interface INotificacionService {
    void notificarPrestamo(Prestamo prestamo);
    void notificarDevolucion(Prestamo prestamo);
}

