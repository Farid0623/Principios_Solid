package repositorio;

import modelo.Usuario;

import java.util.*;

/**
 * Implementación del repositorio de usuarios
 * Sigue el principio de Single Responsibility
 */
public class RepositorioUsuarios implements IRepositorio<Usuario, String> {
    private final Map<String, Usuario> usuarios;

    public RepositorioUsuarios() {
        this.usuarios = new HashMap<>();
    }

    @Override
    public void agregar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        if (usuarios.containsKey(usuario.getId())) {
            throw new IllegalStateException("Ya existe un usuario con el ID: " + usuario.getId());
        }
        usuarios.put(usuario.getId(), usuario);
    }

    @Override
    public void actualizar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        if (!usuarios.containsKey(usuario.getId())) {
            throw new IllegalStateException("No existe el usuario con ID: " + usuario.getId());
        }
        usuarios.put(usuario.getId(), usuario);
    }

    @Override
    public void eliminar(String id) {
        if (!usuarios.containsKey(id)) {
            throw new IllegalStateException("No existe el usuario con ID: " + id);
        }
        usuarios.remove(id);
    }

    @Override
    public Optional<Usuario> buscarPorId(String id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public List<Usuario> obtenerTodos() {
        return new ArrayList<>(usuarios.values());
    }
}

