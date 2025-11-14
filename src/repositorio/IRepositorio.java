package repositorio;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica para repositorios
 * Aplica el principio de Dependency Inversion (DIP)
 * y el principio de Interface Segregation (ISP)
 */
public interface IRepositorio<T, ID> {
    void agregar(T entidad);
    void actualizar(T entidad);
    void eliminar(ID id);
    Optional<T> buscarPorId(ID id);
    List<T> obtenerTodos();
}

