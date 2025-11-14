package modelo;

import java.util.Objects;

/**
 * Representa un usuario de la biblioteca
 * Sigue el principio de Single Responsibility
 */
public class Usuario {
    private final String id;
    private final String nombre;
    private final String email;
    private boolean activo;

    public Usuario(String id, String nombre, String email) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede ser nulo o vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo o vacío");
        }
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.activo = true;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Usuario{id='%s', nombre='%s', email='%s', activo=%s}",
                id, nombre, email, activo ? "Sí" : "No");
    }
}

