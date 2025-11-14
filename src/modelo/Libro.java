package modelo;

import java.util.Objects;

/**
 * Representa un libro en la biblioteca
 * Clase inmutable que sigue el principio de Single Responsibility
 */
public class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final int anioPublicacion;
    private boolean disponible;

    public Libro(String isbn, String titulo, String autor, int anioPublicacion) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("El ISBN no puede ser nulo o vacío");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede ser nulo o vacío");
        }
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.disponible = true;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Libro libro = (Libro) o;
        return isbn.equals(libro.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return String.format("Libro{ISBN='%s', título='%s', autor='%s', año=%d, disponible=%s}",
                isbn, titulo, autor, anioPublicacion, disponible ? "Sí" : "No");
    }
}

