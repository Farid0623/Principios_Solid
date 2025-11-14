package modelo;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa un préstamo de libro
 * Sigue el principio de Single Responsibility
 */
public class Prestamo {
    private final String id;
    private final Usuario usuario;
    private final Libro libro;
    private final LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private boolean devuelto;

    public Prestamo(String id, Usuario usuario, Libro libro, LocalDate fechaPrestamo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede ser nulo o vacío");
        }
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo");
        }
        if (fechaPrestamo == null) {
            throw new IllegalArgumentException("La fecha de préstamo no puede ser nula");
        }
        this.id = id;
        this.usuario = usuario;
        this.libro = libro;
        this.fechaPrestamo = fechaPrestamo;
        this.devuelto = false;
    }

    public String getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Libro getLibro() {
        return libro;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public boolean isDevuelto() {
        return devuelto;
    }

    public void setDevuelto(boolean devuelto) {
        this.devuelto = devuelto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Prestamo prestamo = (Prestamo) o;
        return id.equals(prestamo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Préstamo{id='%s', usuario=%s, libro=%s, fechaPréstamo=%s, fechaDevolución=%s, devuelto=%s}",
                id, usuario.getNombre(), libro.getTitulo(), fechaPrestamo,
                fechaDevolucion != null ? fechaDevolucion : "N/A", devuelto ? "Sí" : "No");
    }
}

