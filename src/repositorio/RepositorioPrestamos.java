package repositorio;

import modelo.Prestamo;
import modelo.Usuario;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación del repositorio de préstamos
 * Sigue el principio de Single Responsibility
 */
public class RepositorioPrestamos implements IRepositorio<Prestamo, String> {
    private final Map<String, Prestamo> prestamos;

    public RepositorioPrestamos() {
        this.prestamos = new HashMap<>();
    }

    @Override
    public void agregar(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo");
        }
        if (prestamos.containsKey(prestamo.getId())) {
            throw new IllegalStateException("Ya existe un préstamo con el ID: " + prestamo.getId());
        }
        prestamos.put(prestamo.getId(), prestamo);
    }

    @Override
    public void actualizar(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo");
        }
        if (!prestamos.containsKey(prestamo.getId())) {
            throw new IllegalStateException("No existe el préstamo con ID: " + prestamo.getId());
        }
        prestamos.put(prestamo.getId(), prestamo);
    }

    @Override
    public void eliminar(String id) {
        if (!prestamos.containsKey(id)) {
            throw new IllegalStateException("No existe el préstamo con ID: " + id);
        }
        prestamos.remove(id);
    }

    @Override
    public Optional<Prestamo> buscarPorId(String id) {
        return Optional.ofNullable(prestamos.get(id));
    }

    @Override
    public List<Prestamo> obtenerTodos() {
        return new ArrayList<>(prestamos.values());
    }

    public List<Prestamo> buscarPorUsuario(Usuario usuario) {
        return prestamos.values().stream()
                .filter(prestamo -> prestamo.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }

    public List<Prestamo> buscarActivos() {
        return prestamos.values().stream()
                .filter(prestamo -> !prestamo.isDevuelto())
                .collect(Collectors.toList());
    }

    public List<Prestamo> buscarActivosPorUsuario(Usuario usuario) {
        return prestamos.values().stream()
                .filter(prestamo -> !prestamo.isDevuelto() && prestamo.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }
}

