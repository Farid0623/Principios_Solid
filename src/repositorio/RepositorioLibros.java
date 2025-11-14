package repositorio;

import modelo.Libro;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación del repositorio de libros
 * Sigue el principio de Single Responsibility
 */
public class RepositorioLibros implements IRepositorio<Libro, String> {
    private final Map<String, Libro> libros;

    public RepositorioLibros() {
        this.libros = new HashMap<>();
    }

    @Override
    public void agregar(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo");
        }
        if (libros.containsKey(libro.getIsbn())) {
            throw new IllegalStateException("Ya existe un libro con el ISBN: " + libro.getIsbn());
        }
        libros.put(libro.getIsbn(), libro);
    }

    @Override
    public void actualizar(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo");
        }
        if (!libros.containsKey(libro.getIsbn())) {
            throw new IllegalStateException("No existe el libro con ISBN: " + libro.getIsbn());
        }
        libros.put(libro.getIsbn(), libro);
    }

    @Override
    public void eliminar(String isbn) {
        if (!libros.containsKey(isbn)) {
            throw new IllegalStateException("No existe el libro con ISBN: " + isbn);
        }
        libros.remove(isbn);
    }

    @Override
    public Optional<Libro> buscarPorId(String isbn) {
        return Optional.ofNullable(libros.get(isbn));
    }

    @Override
    public List<Libro> obtenerTodos() {
        return new ArrayList<>(libros.values());
    }

    public List<Libro> buscarDisponibles() {
        return libros.values().stream()
                .filter(Libro::isDisponible)
                .collect(Collectors.toList());
    }

    public List<Libro> buscarPorAutor(String autor) {
        return libros.values().stream()
                .filter(libro -> libro.getAutor().toLowerCase().contains(autor.toLowerCase()))
                .collect(Collectors.toList());
    }
}

