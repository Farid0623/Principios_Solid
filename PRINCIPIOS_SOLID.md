# Principios SOLID - Explicación Detallada

## 📖 Índice
1. [Single Responsibility Principle (SRP)](#1-single-responsibility-principle-srp)
2. [Open/Closed Principle (OCP)](#2-openclosed-principle-ocp)
3. [Liskov Substitution Principle (LSP)](#3-liskov-substitution-principle-lsp)
4. [Interface Segregation Principle (ISP)](#4-interface-segregation-principle-isp)
5. [Dependency Inversion Principle (DIP)](#5-dependency-inversion-principle-dip)

---

## 1. Single Responsibility Principle (SRP)

### 📌 Definición
**"Una clase debe tener una, y solo una, razón para cambiar"**

Cada clase debe tener una única responsabilidad o propósito en el sistema.

### ✅ Implementación en el Proyecto

#### Ejemplo 1: Clase `Libro`
```java
public class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final int anioPublicacion;
    private boolean disponible;
    
    // Solo representa un libro - no hace préstamos ni validaciones
}
```
✅ **Responsabilidad única**: Representar un libro con sus atributos.

#### Ejemplo 2: Validadores Separados
```java
// ✅ CORRECTO - Una validación por clase
public class ValidadorDisponibilidadLibro implements IValidadorPrestamo {
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        return libro.isDisponible();
    }
}

public class ValidadorLimitePrestamos implements IValidadorPrestamo {
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        return prestamosActivos.size() < LIMITE_PRESTAMOS;
    }
}
```

#### ❌ Contra-ejemplo (Qué NO hacer)
```java
// ❌ INCORRECTO - Múltiples responsabilidades
public class Libro {
    private String isbn;
    
    // Gestión del libro
    public void guardarEnBaseDatos() { }
    
    // Validación de préstamos
    public boolean puedeSerPrestado() { }
    
    // Notificaciones
    public void enviarEmail() { }
    
    // ¡Esta clase tiene MUCHAS razones para cambiar!
}
```

### 💡 Beneficios
- Código más fácil de entender
- Más fácil de mantener y probar
- Menor acoplamiento
- Facilita la reutilización

---

## 2. Open/Closed Principle (OCP)

### 📌 Definición
**"Las entidades de software deben estar abiertas para extensión, pero cerradas para modificación"**

Debes poder agregar nueva funcionalidad sin modificar el código existente.

### ✅ Implementación en el Proyecto

#### Ejemplo 1: Sistema de Validadores Extensible
```java
public interface IValidadorPrestamo {
    boolean puedePrestar(Usuario usuario, Libro libro);
    String obtenerMensajeError();
}

// Validadores existentes (CERRADOS para modificación)
public class ValidadorDisponibilidadLibro implements IValidadorPrestamo { }
public class ValidadorUsuarioActivo implements IValidadorPrestamo { }
public class ValidadorLimitePrestamos implements IValidadorPrestamo { }
```

**¿Necesitas agregar una nueva validación? ¡Solo crea una nueva clase!**

```java
// ✅ EXTENSIÓN sin modificar código existente
public class ValidadorUsuarioSinMora implements IValidadorPrestamo {
    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        // Verificar que el usuario no tenga multas pendientes
        return usuario.getMoraPendiente() == 0;
    }
    
    @Override
    public String obtenerMensajeError() {
        return "El usuario tiene multas pendientes";
    }
}

// Agregar al sistema sin modificar ServicioBiblioteca
validadores.add(new ValidadorUsuarioSinMora());
```

#### Ejemplo 2: Sistema de Notificaciones Extensible
```java
// ✅ Se puede extender fácilmente
public interface INotificacionService {
    void notificarPrestamo(Prestamo prestamo);
    void notificarDevolucion(Prestamo prestamo);
}

// Implementación actual
public class NotificacionConsola implements INotificacionService { }

// Agregar nueva funcionalidad sin modificar código
public class NotificacionEmail implements INotificacionService {
    @Override
    public void notificarPrestamo(Prestamo prestamo) {
        // Enviar email al usuario
        emailService.send(prestamo.getUsuario().getEmail(), "Préstamo realizado", ...);
    }
    
    @Override
    public void notificarDevolucion(Prestamo prestamo) {
        // Enviar email de confirmación
    }
}

public class NotificacionSMS implements INotificacionService { }
```

#### ❌ Contra-ejemplo (Qué NO hacer)
```java
// ❌ INCORRECTO - Modificar código existente para agregar funcionalidad
public class ServicioBiblioteca {
    public Prestamo realizarPrestamo(String usuarioId, String libroIsbn) {
        // Validación 1
        if (!libro.isDisponible()) {
            throw new Exception("No disponible");
        }
        
        // Validación 2
        if (!usuario.isActivo()) {
            throw new Exception("Usuario inactivo");
        }
        
        // ¿Nueva validación? ¡Hay que modificar este método! ❌
        // if (usuario.tieneMora()) { ... }
    }
}
```

### 💡 Beneficios
- Reduce el riesgo de romper funcionalidad existente
- Facilita la escalabilidad
- Promueve el uso de interfaces y polimorfismo
- Código más estable y robusto

---

## 3. Liskov Substitution Principle (LSP)

### 📌 Definición
**"Los objetos de una clase derivada deben poder reemplazar objetos de la clase base sin alterar el funcionamiento del programa"**

Las subclases deben ser sustituibles por sus clases base.

### ✅ Implementación en el Proyecto

#### Ejemplo 1: Repositorios Intercambiables
```java
public interface IRepositorio<T, ID> {
    void agregar(T entidad);
    Optional<T> buscarPorId(ID id);
    List<T> obtenerTodos();
}

// Todas estas implementaciones son intercambiables
public class RepositorioLibros implements IRepositorio<Libro, String> { }
public class RepositorioUsuarios implements IRepositorio<Usuario, String> { }
public class RepositorioPrestamos implements IRepositorio<Prestamo, String> { }
```

```java
// ✅ Se puede sustituir cualquier implementación
IRepositorio<Libro, String> repo1 = new RepositorioLibros();
IRepositorio<Libro, String> repo2 = new RepositorioLibrosMySQL();
IRepositorio<Libro, String> repo3 = new RepositorioLibrosMemoria();

// Todos funcionan igual - mismo comportamiento
repo1.agregar(libro);  // ✅
repo2.agregar(libro);  // ✅
repo3.agregar(libro);  // ✅
```

#### Ejemplo 2: Validadores Sustituibles
```java
IValidadorPrestamo validador1 = new ValidadorDisponibilidadLibro();
IValidadorPrestamo validador2 = new ValidadorUsuarioActivo();
IValidadorPrestamo validador3 = new ValidadorLimitePrestamos(repo);

// Todos pueden usarse de la misma manera
for (IValidadorPrestamo validador : validadores) {
    if (!validador.puedePrestar(usuario, libro)) {
        throw new Exception(validador.obtenerMensajeError());
    }
}
```

#### ❌ Contra-ejemplo (Qué NO hacer)
```java
// ❌ INCORRECTO - Violar el contrato de la interfaz
public class RepositorioLibrosEspecial implements IRepositorio<Libro, String> {
    @Override
    public void agregar(Libro libro) {
        // ❌ Lanza excepción no documentada en la interfaz
        if (libro.getAnioPublicacion() < 2000) {
            throw new UnsupportedOperationException("Solo libros después del 2000");
        }
    }
    
    @Override
    public Optional<Libro> buscarPorId(String id) {
        // ❌ Devuelve null en lugar de Optional.empty()
        return null;
    }
}

// Esto romperá el código que espera el comportamiento estándar
```

### 💡 Beneficios
- Garantiza polimorfismo correcto
- Código más predecible
- Facilita el testing con mocks
- Promueve diseño robusto

---

## 4. Interface Segregation Principle (ISP)

### 📌 Definición
**"Los clientes no deben ser forzados a depender de interfaces que no utilizan"**

Es mejor tener varias interfaces específicas que una interfaz general.

### ✅ Implementación en el Proyecto

#### Ejemplo 1: Interfaces Específicas
```java
// ✅ CORRECTO - Interfaces pequeñas y específicas

// Solo operaciones de repositorio
public interface IRepositorio<T, ID> {
    void agregar(T entidad);
    void actualizar(T entidad);
    void eliminar(ID id);
    Optional<T> buscarPorId(ID id);
    List<T> obtenerTodos();
}

// Solo validación
public interface IValidadorPrestamo {
    boolean puedePrestar(Usuario usuario, Libro libro);
    String obtenerMensajeError();
}

// Solo notificaciones
public interface INotificacionService {
    void notificarPrestamo(Prestamo prestamo);
    void notificarDevolucion(Prestamo prestamo);
}
```

#### ❌ Contra-ejemplo (Qué NO hacer)
```java
// ❌ INCORRECTO - Interfaz demasiado grande
public interface IBibliotecaService {
    // Operaciones de libros
    void agregarLibro(Libro libro);
    void eliminarLibro(String isbn);
    List<Libro> buscarLibros();
    
    // Operaciones de usuarios
    void agregarUsuario(Usuario usuario);
    void eliminarUsuario(String id);
    List<Usuario> buscarUsuarios();
    
    // Operaciones de préstamos
    Prestamo realizarPrestamo(String usuarioId, String libroIsbn);
    void devolverLibro(String prestamoId);
    
    // Notificaciones
    void enviarEmail(String destinatario, String mensaje);
    void enviarSMS(String telefono, String mensaje);
    
    // Reportes
    List<Reporte> generarReporteMensual();
    byte[] generarPDF();
    
    // ¡Una clase que implemente esto tendría que implementar TODO!
}

// Problema: Si solo necesitas gestionar libros, tendrías que implementar TODO
public class GestorLibros implements IBibliotecaService {
    // ❌ Tengo que implementar métodos que no necesito
    @Override
    public void enviarEmail(String destinatario, String mensaje) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void enviarSMS(String telefono, String mensaje) {
        throw new UnsupportedOperationException();
    }
    
    // ... más métodos innecesarios
}
```

### 💡 Beneficios
- Clases más enfocadas
- Menos dependencias innecesarias
- Más fácil de implementar y testear
- Mayor flexibilidad

---

## 5. Dependency Inversion Principle (DIP)

### 📌 Definición
**"Los módulos de alto nivel no deben depender de módulos de bajo nivel. Ambos deben depender de abstracciones"**

Depende de interfaces/abstracciones, no de implementaciones concretas.

### ✅ Implementación en el Proyecto

#### Ejemplo 1: ServicioBiblioteca Depende de Abstracciones
```java
// ✅ CORRECTO - Depende de interfaces (abstracciones)
public class ServicioBiblioteca {
    private final RepositorioLibros repositorioLibros;           // ⚠️ Implementación concreta
    private final List<IValidadorPrestamo> validadores;          // ✅ Abstracción
    private final INotificacionService notificacionService;      // ✅ Abstracción
    
    // Constructor con inyección de dependencias
    public ServicioBiblioteca(
            RepositorioLibros repositorioLibros,
            RepositorioUsuarios repositorioUsuarios,
            RepositorioPrestamos repositorioPrestamos,
            INotificacionService notificacionService) {  // ← Acepta cualquier implementación
        this.repositorioLibros = repositorioLibros;
        this.notificacionService = notificacionService;
        
        // Configura validadores - fácil de extender
        this.validadores = new ArrayList<>();
        validadores.add(new ValidadorUsuarioActivo());
        validadores.add(new ValidadorDisponibilidadLibro());
        validadores.add(new ValidadorLimitePrestamos(repositorioPrestamos));
    }
    
    public Prestamo realizarPrestamo(String usuarioId, String libroIsbn) {
        // Usa la abstracción - no le importa la implementación
        for (IValidadorPrestamo validador : validadores) {
            if (!validador.puedePrestar(usuario, libro)) {
                throw new IllegalStateException(validador.obtenerMensajeError());
            }
        }
        
        // Usa la abstracción - podría ser consola, email, SMS
        notificacionService.notificarPrestamo(prestamo);
    }
}
```

#### Ejemplo 2: Crear el Servicio con Diferentes Implementaciones
```java
// Producción - notificaciones por email
INotificacionService notificacionProd = new NotificacionEmail();
ServicioBiblioteca servicioProd = new ServicioBiblioteca(
    repositorioLibros, repositorioUsuarios, repositorioPrestamos, notificacionProd
);

// Desarrollo - notificaciones por consola
INotificacionService notificacionDev = new NotificacionConsola();
ServicioBiblioteca servicioDev = new ServicioBiblioteca(
    repositorioLibros, repositorioUsuarios, repositorioPrestamos, notificacionDev
);

// Testing - notificaciones simuladas
INotificacionService notificacionTest = new NotificacionMock();
ServicioBiblioteca servicioTest = new ServicioBiblioteca(
    repositorioLibros, repositorioUsuarios, repositorioPrestamos, notificacionTest
);

// ¡El mismo código funciona con diferentes implementaciones!
```

#### ❌ Contra-ejemplo (Qué NO hacer)
```java
// ❌ INCORRECTO - Depende de implementaciones concretas
public class ServicioBiblioteca {
    public Prestamo realizarPrestamo(String usuarioId, String libroIsbn) {
        // ❌ Crea la dependencia directamente
        NotificacionConsola notificacion = new NotificacionConsola();
        notificacion.notificarPrestamo(prestamo);
        
        // Problema: ¿Cómo cambio a email? ¡Tengo que modificar esta clase!
        // Problema: ¿Cómo testeo sin enviar notificaciones reales?
    }
}
```

### 💡 Beneficios
- Código más flexible y adaptable
- Facilita el testing (puedes inyectar mocks)
- Reduce el acoplamiento
- Facilita cambios de implementación

---

## 📊 Resumen Comparativo

| Principio | Pregunta Clave | Beneficio Principal |
|-----------|----------------|---------------------|
| **SRP** | ¿Esta clase hace solo una cosa? | Mantenibilidad |
| **OCP** | ¿Puedo agregar funcionalidad sin modificar código? | Extensibilidad |
| **LSP** | ¿Puedo sustituir esta implementación por otra? | Polimorfismo |
| **ISP** | ¿Esta interfaz es pequeña y específica? | Flexibilidad |
| **DIP** | ¿Dependo de abstracciones? | Bajo acoplamiento |

---

## 🎯 Checklist SOLID

Al escribir código, pregúntate:

- [ ] **SRP**: ¿Puedo describir lo que hace esta clase en una sola frase?
- [ ] **OCP**: ¿Necesito modificar esta clase cada vez que agregan un requisito?
- [ ] **LSP**: ¿Esta subclase mantiene el comportamiento esperado de la interfaz?
- [ ] **ISP**: ¿Esta interfaz tiene métodos que algunos clientes no usan?
- [ ] **DIP**: ¿Estoy creando dependencias concretas en lugar de recibirlas?

---

## 💡 Conclusión

Los principios SOLID no son reglas estrictas, sino **guías** para escribir código:
- ✅ Más mantenible
- ✅ Más testeable
- ✅ Más flexible
- ✅ Más escalable
- ✅ Menos acoplado

**¡Practícalos y verás la diferencia en la calidad de tu código!** 🚀

