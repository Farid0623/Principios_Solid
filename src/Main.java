import modelo.Libro;
import modelo.Prestamo;
import modelo.Usuario;
import repositorio.RepositorioLibros;
import repositorio.RepositorioPrestamos;
import repositorio.RepositorioUsuarios;
import servicio.INotificacionService;
import servicio.NotificacionConsola;
import servicio.ServicioBiblioteca;

import java.util.List;

/**
 * Sistema de Gestión de Biblioteca
 * Aplicando los Principios SOLID:
 *
 * 1. Single Responsibility Principle (SRP):
 *    - Cada clase tiene una única responsabilidad
 *    - Libro, Usuario, Prestamo: solo representan entidades
 *    - Repositorios: solo gestionan persistencia
 *    - Validadores: solo validan una regla específica
 *    - ServicioBiblioteca: solo coordina operaciones
 *
 * 2. Open/Closed Principle (OCP):
 *    - El sistema es abierto a extensión mediante nuevos validadores
 *    - Se pueden agregar nuevas implementaciones de INotificacionService sin modificar código existente
 *    - Se pueden agregar nuevos repositorios implementando IRepositorio
 *
 * 3. Liskov Substitution Principle (LSP):
 *    - Todas las implementaciones de interfaces pueden sustituirse sin romper funcionalidad
 *    - Los validadores son intercambiables
 *
 * 4. Interface Segregation Principle (ISP):
 *    - Interfaces pequeñas y específicas (IRepositorio, IValidadorPrestamo, INotificacionService)
 *    - Los clientes no dependen de métodos que no usan
 *
 * 5. Dependency Inversion Principle (DIP):
 *    - ServicioBiblioteca depende de abstracciones (interfaces)
 *    - No depende de implementaciones concretas
 */
void main() {
    System.out.println("╔═══════════════════════════════════════════════════════╗");
    System.out.println("║   SISTEMA DE GESTIÓN DE BIBLIOTECA - PRINCIPIOS SOLID ║");
    System.out.println("╚═══════════════════════════════════════════════════════╝\n");

    // Inicializar repositorios
    RepositorioLibros repositorioLibros = new RepositorioLibros();
    RepositorioUsuarios repositorioUsuarios = new RepositorioUsuarios();
    RepositorioPrestamos repositorioPrestamos = new RepositorioPrestamos();

    // Inicializar servicio de notificaciones (fácilmente intercambiable)
    INotificacionService notificacionService = new NotificacionConsola();

    // Inicializar servicio de biblioteca
    ServicioBiblioteca biblioteca = new ServicioBiblioteca(
            repositorioLibros,
            repositorioUsuarios,
            repositorioPrestamos,
            notificacionService
    );

    try {
        // ========== REGISTRAR LIBROS ==========
        System.out.println("\n📚 REGISTRANDO LIBROS EN EL SISTEMA");
        System.out.println("─────────────────────────────────────");

        Libro libro1 = new Libro("978-0134685991", "Effective Java", "Joshua Bloch", 2017);
        Libro libro2 = new Libro("978-0596009205", "Head First Design Patterns", "Eric Freeman", 2004);
        Libro libro3 = new Libro("978-0132350884", "Clean Code", "Robert C. Martin", 2008);
        Libro libro4 = new Libro("978-0201633610", "Design Patterns", "Gang of Four", 1994);

        biblioteca.registrarLibro(libro1);
        biblioteca.registrarLibro(libro2);
        biblioteca.registrarLibro(libro3);
        biblioteca.registrarLibro(libro4);

        // ========== REGISTRAR USUARIOS ==========
        System.out.println("\n👥 REGISTRANDO USUARIOS EN EL SISTEMA");
        System.out.println("─────────────────────────────────────");

        Usuario usuario1 = new Usuario("U001", "Juan Pérez", "juan.perez@email.com");
        Usuario usuario2 = new Usuario("U002", "María García", "maria.garcia@email.com");
        Usuario usuario3 = new Usuario("U003", "Carlos Rodríguez", "carlos.rodriguez@email.com");

        biblioteca.registrarUsuario(usuario1);
        biblioteca.registrarUsuario(usuario2);
        biblioteca.registrarUsuario(usuario3);

        // ========== LISTAR LIBROS DISPONIBLES ==========
        System.out.println("\n📖 LIBROS DISPONIBLES");
        System.out.println("─────────────────────────────────────");
        List<Libro> librosDisponibles = biblioteca.listarLibrosDisponibles();
        librosDisponibles.forEach(libro -> System.out.println("  • " + libro));

        // ========== REALIZAR PRÉSTAMOS ==========
        System.out.println("\n📤 REALIZANDO PRÉSTAMOS");
        System.out.println("─────────────────────────────────────");

        Prestamo prestamo1 = biblioteca.realizarPrestamo("U001", "978-0134685991");
        Prestamo prestamo2 = biblioteca.realizarPrestamo("U001", "978-0596009205");
        Prestamo prestamo3 = biblioteca.realizarPrestamo("U002", "978-0132350884");

        // ========== LISTAR PRÉSTAMOS ACTIVOS DE UN USUARIO ==========
        System.out.println("\n📋 PRÉSTAMOS ACTIVOS DE JUAN PÉREZ");
        System.out.println("─────────────────────────────────────");
        List<Prestamo> prestamosUsuario1 = biblioteca.listarPrestamosUsuario("U001");
        prestamosUsuario1.forEach(prestamo -> System.out.println("  • " + prestamo));

        // ========== LISTAR LIBROS DISPONIBLES DESPUÉS DE PRÉSTAMOS ==========
        System.out.println("\n📖 LIBROS DISPONIBLES (DESPUÉS DE PRÉSTAMOS)");
        System.out.println("─────────────────────────────────────");
        librosDisponibles = biblioteca.listarLibrosDisponibles();
        if (librosDisponibles.isEmpty()) {
            System.out.println("  No hay libros disponibles en este momento");
        } else {
            librosDisponibles.forEach(libro -> System.out.println("  • " + libro));
        }

        // ========== INTENTAR PRÉSTAMO CON VALIDACIÓN ==========
        System.out.println("\n⚠️  PROBANDO VALIDACIONES");
        System.out.println("─────────────────────────────────────");

        try {
            System.out.println("Intentando prestar un libro no disponible...");
            biblioteca.realizarPrestamo("U002", "978-0134685991");
        } catch (IllegalStateException e) {
            System.out.println("✗ Error esperado: " + e.getMessage());
        }

        try {
            System.out.println("\nIntentando exceder el límite de préstamos...");
            biblioteca.realizarPrestamo("U001", "978-0201633610");
        } catch (IllegalStateException e) {
            System.out.println("✗ Error esperado: " + e.getMessage());
        }

        // ========== DEVOLVER LIBROS ==========
        System.out.println("\n📥 DEVOLVIENDO LIBROS");
        System.out.println("─────────────────────────────────────");

        biblioteca.devolverLibro(prestamo1.getId());
        biblioteca.devolverLibro(prestamo2.getId());

        // ========== LISTAR TODOS LOS PRÉSTAMOS ACTIVOS ==========
        System.out.println("\n📊 TODOS LOS PRÉSTAMOS ACTIVOS EN EL SISTEMA");
        System.out.println("─────────────────────────────────────");
        List<Prestamo> prestamosActivos = biblioteca.listarPrestamosActivos();
        if (prestamosActivos.isEmpty()) {
            System.out.println("  No hay préstamos activos");
        } else {
            prestamosActivos.forEach(prestamo -> System.out.println("  • " + prestamo));
        }

        // ========== REALIZAR MÁS PRÉSTAMOS ==========
        System.out.println("\n📤 REALIZANDO MÁS PRÉSTAMOS");
        System.out.println("─────────────────────────────────────");

        biblioteca.realizarPrestamo("U001", "978-0134685991");
        biblioteca.realizarPrestamo("U003", "978-0596009205");

        // ========== RESUMEN FINAL ==========
        System.out.println("\n📊 RESUMEN FINAL DEL SISTEMA");
        System.out.println("═════════════════════════════════════");
        System.out.println("Total de libros registrados: " + repositorioLibros.obtenerTodos().size());
        System.out.println("Libros disponibles: " + biblioteca.listarLibrosDisponibles().size());
        System.out.println("Total de usuarios: " + repositorioUsuarios.obtenerTodos().size());
        System.out.println("Préstamos activos: " + biblioteca.listarPrestamosActivos().size());
        System.out.println("Total de transacciones: " + repositorioPrestamos.obtenerTodos().size());

        System.out.println("\n✓ Sistema ejecutado exitosamente!");
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("  PRINCIPIOS SOLID IMPLEMENTADOS CORRECTAMENTE");
        System.out.println("═══════════════════════════════════════════════════════");

    } catch (Exception e) {
        System.err.println("\n✗ Error en el sistema: " + e.getMessage());
        e.printStackTrace();
    }
}
