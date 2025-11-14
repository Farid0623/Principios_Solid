# Guía de Extensión del Sistema

## 🚀 Cómo Extender el Sistema Sin Modificar Código Existente

Esta guía muestra cómo agregar nuevas funcionalidades al sistema aplicando el principio **Open/Closed** (abierto para extensión, cerrado para modificación).

---

## 📝 Caso 1: Agregar Validación de Multas

### Requisito
"Los usuarios con multas pendientes no pueden tomar préstamos"

### Solución

#### Paso 1: Extender el modelo Usuario (si es necesario)
```java
// En Usuario.java - agregar campo de mora
private double moraPendiente = 0.0;

public double getMoraPendiente() {
    return moraPendiente;
}

public void setMoraPendiente(double moraPendiente) {
    this.moraPendiente = moraPendiente;
}
```

#### Paso 2: Crear el nuevo validador
```java
package servicio;

import modelo.Libro;
import modelo.Usuario;

/**
 * Valida que el usuario no tenga multas pendientes
 * ✅ EXTENSIÓN - No modifica código existente
 */
public class ValidadorSinMora implements IValidadorPrestamo {
    private String mensajeError;

    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        if (usuario.getMoraPendiente() > 0) {
            mensajeError = String.format(
                "El usuario tiene una multa pendiente de $%.2f",
                usuario.getMoraPendiente()
            );
            return false;
        }
        return true;
    }

    @Override
    public String obtenerMensajeError() {
        return mensajeError;
    }
}
```

#### Paso 3: Registrar el validador en ServicioBiblioteca
```java
// En el constructor de ServicioBiblioteca
validadores.add(new ValidadorUsuarioActivo());
validadores.add(new ValidadorDisponibilidadLibro());
validadores.add(new ValidadorLimitePrestamos(repositorioPrestamos));
validadores.add(new ValidadorSinMora()); // ✅ Nueva línea
```

### ✅ Resultado
- ✅ No modificaste ninguna clase existente
- ✅ Agregaste funcionalidad nueva
- ✅ El validador se integra automáticamente

---

## 📧 Caso 2: Agregar Notificaciones por Email

### Requisito
"Enviar emails en lugar de mostrar en consola"

### Solución

#### Paso 1: Crear la implementación de email
```java
package servicio;

import modelo.Prestamo;

/**
 * Implementación de notificaciones por email
 * ✅ EXTENSIÓN - No modifica código existente
 */
public class NotificacionEmail implements INotificacionService {
    private final String servidorSMTP;
    private final String usuario;
    private final String password;

    public NotificacionEmail(String servidorSMTP, String usuario, String password) {
        this.servidorSMTP = servidorSMTP;
        this.usuario = usuario;
        this.password = password;
    }

    @Override
    public void notificarPrestamo(Prestamo prestamo) {
        String destinatario = prestamo.getUsuario().getEmail();
        String asunto = "Préstamo Realizado - Biblioteca";
        String mensaje = String.format(
            "Hola %s,\n\n" +
            "Has tomado prestado el libro:\n" +
            "Título: %s\n" +
            "Autor: %s\n" +
            "Fecha: %s\n\n" +
            "Recuerda devolverlo en 15 días.\n\n" +
            "Saludos,\nBiblioteca Municipal",
            prestamo.getUsuario().getNombre(),
            prestamo.getLibro().getTitulo(),
            prestamo.getLibro().getAutor(),
            prestamo.getFechaPrestamo()
        );

        enviarEmail(destinatario, asunto, mensaje);
    }

    @Override
    public void notificarDevolucion(Prestamo prestamo) {
        String destinatario = prestamo.getUsuario().getEmail();
        String asunto = "Devolución Confirmada - Biblioteca";
        String mensaje = String.format(
            "Hola %s,\n\n" +
            "Has devuelto el libro:\n" +
            "Título: %s\n" +
            "Fecha de devolución: %s\n\n" +
            "¡Gracias por usar nuestros servicios!\n\n" +
            "Saludos,\nBiblioteca Municipal",
            prestamo.getUsuario().getNombre(),
            prestamo.getLibro().getTitulo(),
            prestamo.getFechaDevolucion()
        );

        enviarEmail(destinatario, asunto, mensaje);
    }

    private void enviarEmail(String destinatario, String asunto, String mensaje) {
        // Aquí iría la lógica real de envío de email
        // Por ejemplo, usando JavaMail API
        System.out.println("📧 Enviando email a: " + destinatario);
        System.out.println("Asunto: " + asunto);
        System.out.println("Mensaje: " + mensaje);
        // TODO: Implementar con JavaMail o servicio externo
    }
}
```

#### Paso 2: Usar en Main.java
```java
// Cambiar de:
INotificacionService notificacionService = new NotificacionConsola();

// A:
INotificacionService notificacionService = new NotificacionEmail(
    "smtp.gmail.com",
    "biblioteca@email.com",
    "password123"
);

ServicioBiblioteca biblioteca = new ServicioBiblioteca(
    repositorioLibros,
    repositorioUsuarios,
    repositorioPrestamos,
    notificacionService  // ✅ Usa email automáticamente
);
```

### ✅ Resultado
- ✅ ServicioBiblioteca no cambió
- ✅ Puedes cambiar entre implementaciones fácilmente
- ✅ Puedes tener múltiples implementaciones

---

## 🔔 Caso 3: Notificaciones Múltiples

### Requisito
"Enviar notificaciones por consola Y por email al mismo tiempo"

### Solución

#### Paso 1: Crear notificador compuesto
```java
package servicio;

import modelo.Prestamo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Notificador que envía a múltiples destinos
 * Patrón Composite
 */
public class NotificacionMultiple implements INotificacionService {
    private final List<INotificacionService> notificadores;

    public NotificacionMultiple(INotificacionService... notificadores) {
        this.notificadores = new ArrayList<>(Arrays.asList(notificadores));
    }

    public void agregarNotificador(INotificacionService notificador) {
        notificadores.add(notificador);
    }

    @Override
    public void notificarPrestamo(Prestamo prestamo) {
        for (INotificacionService notificador : notificadores) {
            notificador.notificarPrestamo(prestamo);
        }
    }

    @Override
    public void notificarDevolucion(Prestamo prestamo) {
        for (INotificacionService notificador : notificadores) {
            notificador.notificarDevolucion(prestamo);
        }
    }
}
```

#### Paso 2: Usar en Main.java
```java
// Crear notificadores individuales
INotificacionService consola = new NotificacionConsola();
INotificacionService email = new NotificacionEmail("smtp.gmail.com", "user", "pass");
INotificacionService sms = new NotificacionSMS("api-key");

// Combinarlos
INotificacionService notificacionMultiple = new NotificacionMultiple(
    consola,
    email,
    sms
);

// Usar en el servicio
ServicioBiblioteca biblioteca = new ServicioBiblioteca(
    repositorioLibros,
    repositorioUsuarios,
    repositorioPrestamos,
    notificacionMultiple  // ✅ Notifica a todos
);
```

---

## 💾 Caso 4: Persistencia en Base de Datos

### Requisito
"Guardar los datos en MySQL en lugar de memoria"

### Solución

#### Paso 1: Crear implementación con base de datos
```java
package repositorio;

import modelo.Libro;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de libros con persistencia en MySQL
 * ✅ EXTENSIÓN - Implementa la misma interfaz
 */
public class RepositorioLibrosMySQL implements IRepositorio<Libro, String> {
    private final Connection conexion;

    public RepositorioLibrosMySQL(String url, String usuario, String password)
            throws SQLException {
        this.conexion = DriverManager.getConnection(url, usuario, password);
    }

    @Override
    public void agregar(Libro libro) {
        String sql = "INSERT INTO libros (isbn, titulo, autor, anio, disponible) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, libro.getIsbn());
            stmt.setString(2, libro.getTitulo());
            stmt.setString(3, libro.getAutor());
            stmt.setInt(4, libro.getAnioPublicacion());
            stmt.setBoolean(5, libro.isDisponible());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar libro", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorId(String isbn) {
        String sql = "SELECT * FROM libros WHERE isbn = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, isbn);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Libro libro = new Libro(
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getInt("anio")
                );
                libro.setDisponible(rs.getBoolean("disponible"));
                return Optional.of(libro);
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar libro", e);
        }
    }

    @Override
    public List<Libro> obtenerTodos() {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT * FROM libros";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Libro libro = new Libro(
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getInt("anio")
                );
                libro.setDisponible(rs.getBoolean("disponible"));
                libros.add(libro);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener libros", e);
        }
        
        return libros;
    }

    @Override
    public void actualizar(Libro libro) {
        String sql = "UPDATE libros SET titulo = ?, autor = ?, anio = ?, " +
                     "disponible = ? WHERE isbn = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, libro.getTitulo());
            stmt.setString(2, libro.getAutor());
            stmt.setInt(3, libro.getAnioPublicacion());
            stmt.setBoolean(4, libro.isDisponible());
            stmt.setString(5, libro.getIsbn());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar libro", e);
        }
    }

    @Override
    public void eliminar(String isbn) {
        String sql = "DELETE FROM libros WHERE isbn = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, isbn);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar libro", e);
        }
    }
}
```

#### Paso 2: Usar en Main.java
```java
// Cambiar de:
RepositorioLibros repositorioLibros = new RepositorioLibros();

// A:
RepositorioLibros repositorioLibros = new RepositorioLibrosMySQL(
    "jdbc:mysql://localhost:3306/biblioteca",
    "usuario",
    "password"
);

// ✅ El resto del código no cambia - gracias a las interfaces!
```

---

## 📊 Caso 5: Agregar Sistema de Reportes

### Requisito
"Generar reportes de préstamos mensuales"

### Solución

#### Paso 1: Crear servicio de reportes
```java
package servicio;

import modelo.Prestamo;
import repositorio.RepositorioPrestamos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio para generar reportes
 * ✅ Nueva funcionalidad sin modificar código existente
 */
public class ServicioReportes {
    private final RepositorioPrestamos repositorioPrestamos;

    public ServicioReportes(RepositorioPrestamos repositorioPrestamos) {
        this.repositorioPrestamos = repositorioPrestamos;
    }

    public void generarReporteMensual(int anio, int mes) {
        List<Prestamo> prestamos = repositorioPrestamos.obtenerTodos();
        
        List<Prestamo> prestamosDelMes = prestamos.stream()
            .filter(p -> p.getFechaPrestamo().getYear() == anio)
            .filter(p -> p.getFechaPrestamo().getMonthValue() == mes)
            .collect(Collectors.toList());

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║     REPORTE MENSUAL DE PRÉSTAMOS     ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.printf("Período: %d/%d\n\n", mes, anio);
        
        System.out.println("Total de préstamos: " + prestamosDelMes.size());
        
        long prestamosActivos = prestamosDelMes.stream()
            .filter(p -> !p.isDevuelto())
            .count();
        System.out.println("Préstamos activos: " + prestamosActivos);
        System.out.println("Préstamos devueltos: " + (prestamosDelMes.size() - prestamosActivos));

        // Libros más prestados
        Map<String, Long> librosMasPrestados = prestamosDelMes.stream()
            .collect(Collectors.groupingBy(
                p -> p.getLibro().getTitulo(),
                Collectors.counting()
            ));

        System.out.println("\n📚 Libros más prestados:");
        librosMasPrestados.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.printf("  • %s: %d préstamos\n", 
                entry.getKey(), entry.getValue()));
    }

    public void generarReporteUsuario(String usuarioId) {
        List<Prestamo> prestamos = repositorioPrestamos.obtenerTodos();
        
        List<Prestamo> prestamosUsuario = prestamos.stream()
            .filter(p -> p.getUsuario().getId().equals(usuarioId))
            .collect(Collectors.toList());

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      HISTORIAL DE USUARIO            ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("Usuario: " + prestamosUsuario.get(0).getUsuario().getNombre());
        System.out.println("\nTotal de préstamos: " + prestamosUsuario.size());
        
        System.out.println("\n📖 Libros prestados:");
        prestamosUsuario.forEach(p -> {
            String estado = p.isDevuelto() ? "✓ Devuelto" : "⏳ Activo";
            System.out.printf("  • %s [%s] - %s\n",
                p.getLibro().getTitulo(),
                estado,
                p.getFechaPrestamo()
            );
        });
    }
}
```

#### Paso 2: Usar en Main.java
```java
// Crear servicio de reportes
ServicioReportes servicioReportes = new ServicioReportes(repositorioPrestamos);

// Generar reportes
servicioReportes.generarReporteMensual(2025, 11);
servicioReportes.generarReporteUsuario("U001");
```

---

## 🔍 Caso 6: Búsqueda Avanzada de Libros

### Requisito
"Buscar libros por título, autor o ISBN"

### Solución

#### Paso 1: Extender RepositorioLibros
```java
// En RepositorioLibros.java - agregar métodos
public List<Libro> buscarPorTitulo(String titulo) {
    return libros.values().stream()
        .filter(libro -> libro.getTitulo().toLowerCase()
            .contains(titulo.toLowerCase()))
        .collect(Collectors.toList());
}

public List<Libro> buscarPorAutor(String autor) {
    return libros.values().stream()
        .filter(libro -> libro.getAutor().toLowerCase()
            .contains(autor.toLowerCase()))
        .collect(Collectors.toList());
}

public List<Libro> buscarPorAnio(int anio) {
    return libros.values().stream()
        .filter(libro -> libro.getAnioPublicacion() == anio)
        .collect(Collectors.toList());
}
```

#### Paso 2: Crear servicio de búsqueda
```java
package servicio;

import modelo.Libro;
import repositorio.RepositorioLibros;
import java.util.List;

public class ServicioBusqueda {
    private final RepositorioLibros repositorioLibros;

    public ServicioBusqueda(RepositorioLibros repositorioLibros) {
        this.repositorioLibros = repositorioLibros;
    }

    public void buscarLibros(String criterio) {
        System.out.println("\n🔍 Resultados de búsqueda para: " + criterio);
        
        List<Libro> resultados = repositorioLibros.obtenerTodos().stream()
            .filter(libro -> 
                libro.getTitulo().toLowerCase().contains(criterio.toLowerCase()) ||
                libro.getAutor().toLowerCase().contains(criterio.toLowerCase()) ||
                libro.getIsbn().contains(criterio))
            .collect(Collectors.toList());

        if (resultados.isEmpty()) {
            System.out.println("  No se encontraron resultados");
        } else {
            resultados.forEach(libro -> 
                System.out.println("  • " + libro));
        }
    }
}
```

---

## 📝 Resumen de Extensiones

| Extensión | Archivos Nuevos | Archivos Modificados | Principio SOLID |
|-----------|-----------------|----------------------|-----------------|
| Validación de multas | ValidadorSinMora.java | ServicioBiblioteca (1 línea) | OCP |
| Notificaciones email | NotificacionEmail.java | Main.java (cambio config) | OCP, DIP |
| Notificaciones múltiples | NotificacionMultiple.java | Main.java (cambio config) | OCP, Composite |
| Persistencia MySQL | RepositorioLibrosMySQL.java | Main.java (cambio config) | OCP, DIP |
| Sistema de reportes | ServicioReportes.java | Ninguno | SRP, OCP |
| Búsqueda avanzada | ServicioBusqueda.java | RepositorioLibros (métodos) | SRP |

## ✅ Ventajas de Esta Arquitectura

1. **Fácil de extender**: Nuevas funcionalidades sin modificar código existente
2. **Bajo riesgo**: No rompes funcionalidad existente
3. **Testing simple**: Pruebas aisladas de cada componente
4. **Mantenimiento**: Cambios localizados
5. **Flexibilidad**: Múltiples implementaciones de la misma interfaz

---

**¡Con SOLID, tu código crece sin dolor!** 🚀

