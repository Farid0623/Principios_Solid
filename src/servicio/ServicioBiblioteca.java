package servicio;

import modelo.Libro;
import modelo.Prestamo;
import modelo.Usuario;
import repositorio.RepositorioLibros;
import repositorio.RepositorioPrestamos;
import repositorio.RepositorioUsuarios;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Servicio principal de la biblioteca
 * Coordina las operaciones entre repositorios y validadores
 * Aplica los principios SOLID:
 * - Single Responsibility: Solo coordina operaciones de biblioteca
 * - Open/Closed: Extensible mediante validadores e interfaces
 * - Liskov Substitution: Usa interfaces para dependencias
 * - Interface Segregation: Interfaces específicas para cada responsabilidad
 * - Dependency Inversion: Depende de abstracciones (interfaces)
 */
public class ServicioBiblioteca {
    private final RepositorioLibros repositorioLibros;
    private final RepositorioUsuarios repositorioUsuarios;
    private final RepositorioPrestamos repositorioPrestamos;
    private final List<IValidadorPrestamo> validadores;
    private final INotificacionService notificacionService;

    public ServicioBiblioteca(RepositorioLibros repositorioLibros,
                             RepositorioUsuarios repositorioUsuarios,
                             RepositorioPrestamos repositorioPrestamos,
                             INotificacionService notificacionService) {
        this.repositorioLibros = repositorioLibros;
        this.repositorioUsuarios = repositorioUsuarios;
        this.repositorioPrestamos = repositorioPrestamos;
        this.notificacionService = notificacionService;
        this.validadores = new ArrayList<>();

        // Configurar validadores (se pueden agregar más fácilmente)
        validadores.add(new ValidadorUsuarioActivo());
        validadores.add(new ValidadorDisponibilidadLibro());
        validadores.add(new ValidadorLimitePrestamos(repositorioPrestamos));
    }

    /**
     * Registra un nuevo libro en el sistema
     */
    public void registrarLibro(Libro libro) {
        repositorioLibros.agregar(libro);
        System.out.println("✓ Libro registrado exitosamente: " + libro.getTitulo());
    }

    /**
     * Registra un nuevo usuario en el sistema
     */
    public void registrarUsuario(Usuario usuario) {
        repositorioUsuarios.agregar(usuario);
        System.out.println("✓ Usuario registrado exitosamente: " + usuario.getNombre());
    }

    /**
     * Realiza un préstamo de libro
     */
    public Prestamo realizarPrestamo(String usuarioId, String libroIsbn) {
        // Buscar usuario y libro
        Usuario usuario = repositorioUsuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));

        Libro libro = repositorioLibros.buscarPorId(libroIsbn)
                .orElseThrow(() -> new IllegalArgumentException("Libro no encontrado: " + libroIsbn));

        // Validar el préstamo usando todos los validadores
        for (IValidadorPrestamo validador : validadores) {
            if (!validador.puedePrestar(usuario, libro)) {
                throw new IllegalStateException("No se puede realizar el préstamo: " +
                        validador.obtenerMensajeError());
            }
        }

        // Crear el préstamo
        String prestamoId = UUID.randomUUID().toString();
        Prestamo prestamo = new Prestamo(prestamoId, usuario, libro, LocalDate.now());

        // Actualizar disponibilidad del libro
        libro.setDisponible(false);
        repositorioLibros.actualizar(libro);

        // Guardar el préstamo
        repositorioPrestamos.agregar(prestamo);

        // Notificar
        notificacionService.notificarPrestamo(prestamo);

        System.out.println("✓ Préstamo realizado exitosamente");
        return prestamo;
    }

    /**
     * Procesa la devolución de un libro
     */
    public void devolverLibro(String prestamoId) {
        Prestamo prestamo = repositorioPrestamos.buscarPorId(prestamoId)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado: " + prestamoId));

        if (prestamo.isDevuelto()) {
            throw new IllegalStateException("Este préstamo ya ha sido devuelto");
        }

        // Actualizar el préstamo
        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setDevuelto(true);
        repositorioPrestamos.actualizar(prestamo);

        // Actualizar disponibilidad del libro
        Libro libro = prestamo.getLibro();
        libro.setDisponible(true);
        repositorioLibros.actualizar(libro);

        // Notificar
        notificacionService.notificarDevolucion(prestamo);

        System.out.println("✓ Libro devuelto exitosamente");
    }

    /**
     * Lista todos los libros disponibles
     */
    public List<Libro> listarLibrosDisponibles() {
        return repositorioLibros.buscarDisponibles();
    }

    /**
     * Lista los préstamos activos de un usuario
     */
    public List<Prestamo> listarPrestamosUsuario(String usuarioId) {
        Usuario usuario = repositorioUsuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));
        return repositorioPrestamos.buscarActivosPorUsuario(usuario);
    }

    /**
     * Lista todos los préstamos activos
     */
    public List<Prestamo> listarPrestamosActivos() {
        return repositorioPrestamos.buscarActivos();
    }

    public RepositorioLibros getRepositorioLibros() {
        return repositorioLibros;
    }

    public RepositorioUsuarios getRepositorioUsuarios() {
        return repositorioUsuarios;
    }

    public RepositorioPrestamos getRepositorioPrestamos() {
        return repositorioPrestamos;
    }
}

