# Sistema de Gestión de Biblioteca - Principios SOLID

## 📚 Descripción del Proyecto

Sistema completo de gestión de biblioteca que permite administrar libros, usuarios y operaciones de préstamo/devolución. Este proyecto está diseñado aplicando **todos los principios SOLID** y siguiendo las mejores prácticas de programación orientada a objetos.

## 🎯 Características

- ✅ Registro y gestión de libros
- ✅ Registro y gestión de usuarios
- ✅ Sistema de préstamos con validaciones
- ✅ Devolución de libros
- ✅ Límite de 3 préstamos activos por usuario
- ✅ Notificaciones de transacciones
- ✅ Consulta de disponibilidad de libros
- ✅ Historial de préstamos

## 🏗️ Arquitectura del Sistema

```
src/
├── Main.java                           # Punto de entrada del sistema
├── modelo/                             # Entidades del dominio
│   ├── Libro.java                      # Representa un libro
│   ├── Usuario.java                    # Representa un usuario
│   └── Prestamo.java                   # Representa una transacción de préstamo
├── repositorio/                        # Capa de persistencia
│   ├── IRepositorio.java               # Interfaz genérica de repositorio
│   ├── RepositorioLibros.java          # Gestión de libros
│   ├── RepositorioUsuarios.java        # Gestión de usuarios
│   └── RepositorioPrestamos.java       # Gestión de préstamos
└── servicio/                           # Lógica de negocio
    ├── ServicioBiblioteca.java         # Servicio principal
    ├── IValidadorPrestamo.java         # Interfaz de validadores
    ├── ValidadorDisponibilidadLibro.java
    ├── ValidadorUsuarioActivo.java
    ├── ValidadorLimitePrestamos.java
    ├── INotificacionService.java       # Interfaz de notificaciones
    └── NotificacionConsola.java        # Implementación de notificaciones
```

## 🔧 Principios SOLID Implementados

### 1️⃣ **Single Responsibility Principle (SRP)**
Cada clase tiene una única responsabilidad:

- **Libro, Usuario, Prestamo**: Solo representan entidades del dominio
- **Repositorios**: Solo gestionan la persistencia de datos
- **Validadores**: Cada uno valida una regla específica
- **ServicioBiblioteca**: Coordina las operaciones del sistema
- **NotificacionConsola**: Solo maneja las notificaciones

### 2️⃣ **Open/Closed Principle (OCP)**
El sistema está abierto a extensión pero cerrado a modificación:

- Se pueden agregar nuevos validadores sin modificar `ServicioBiblioteca`
- Se pueden implementar nuevos servicios de notificación (email, SMS) sin cambiar el código existente
- Se pueden crear nuevos repositorios implementando `IRepositorio`

**Ejemplo**: Para agregar validación de usuario moroso:
```java
public class ValidadorUsuarioSinMora implements IValidadorPrestamo {
    // Implementación sin modificar código existente
}
```

### 3️⃣ **Liskov Substitution Principle (LSP)**
Las implementaciones pueden sustituirse sin romper la funcionalidad:

- Cualquier implementación de `IRepositorio` funciona igual
- Cualquier validador puede usarse intercambiablemente
- Se puede cambiar `NotificacionConsola` por `NotificacionEmail` sin problemas

### 4️⃣ **Interface Segregation Principle (ISP)**
Interfaces pequeñas y específicas:

- `IRepositorio<T, ID>`: Operaciones básicas de persistencia
- `IValidadorPrestamo`: Solo validación de préstamos
- `INotificacionService`: Solo notificaciones

Los clientes no dependen de métodos que no usan.

### 5️⃣ **Dependency Inversion Principle (DIP)**
Las clases dependen de abstracciones, no de implementaciones:

```java
public class ServicioBiblioteca {
    private final INotificacionService notificacionService; // ✅ Depende de abstracción
    private final List<IValidadorPrestamo> validadores;    // ✅ Depende de abstracción
    // No depende directamente de NotificacionConsola o ValidadorEspecifico
}
```

## 🚀 Cómo Ejecutar

### Opción 1: Desde línea de comandos
```bash
# Compilar
javac -d out src/Main.java src/modelo/*.java src/repositorio/*.java src/servicio/*.java

# Ejecutar
java --enable-preview src/Main.java
```

### Opción 2: Desde IntelliJ IDEA
1. Abrir el proyecto en IntelliJ
2. Click derecho en `Main.java`
3. Seleccionar "Run Main.main()"

## 📖 Uso del Sistema

### Registrar un Libro
```java
Libro libro = new Libro("978-0134685991", "Effective Java", "Joshua Bloch", 2017);
biblioteca.registrarLibro(libro);
```

### Registrar un Usuario
```java
Usuario usuario = new Usuario("U001", "Juan Pérez", "juan.perez@email.com");
biblioteca.registrarUsuario(usuario);
```

### Realizar un Préstamo
```java
Prestamo prestamo = biblioteca.realizarPrestamo("U001", "978-0134685991");
```

### Devolver un Libro
```java
biblioteca.devolverLibro(prestamo.getId());
```

### Consultar Libros Disponibles
```java
List<Libro> disponibles = biblioteca.listarLibrosDisponibles();
```

## 🛡️ Validaciones Implementadas

1. **ValidadorUsuarioActivo**: Verifica que el usuario esté activo
2. **ValidadorDisponibilidadLibro**: Verifica que el libro esté disponible
3. **ValidadorLimitePrestamos**: Verifica que el usuario no exceda 3 préstamos activos

## ✨ Buenas Prácticas Aplicadas

### 1. **Inmutabilidad**
- Los campos clave (ISBN, ID) son `final`
- Uso de `Optional` para valores que pueden ser nulos

### 2. **Validación de Entrada**
```java
if (isbn == null || isbn.trim().isEmpty()) {
    throw new IllegalArgumentException("El ISBN no puede ser nulo o vacío");
}
```

### 3. **Encapsulamiento**
- Todos los campos son privados
- Acceso controlado mediante getters/setters

### 4. **Uso de Interfaces**
- Programar contra interfaces, no implementaciones
- Facilita testing y extensibilidad

### 5. **Manejo de Excepciones**
```java
Usuario usuario = repositorioUsuarios.buscarPorId(usuarioId)
    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
```

### 6. **Código Limpio**
- Nombres descriptivos
- Métodos pequeños y enfocados
- Comentarios JavaDoc en clases principales

### 7. **Streams y Lambdas**
```java
return libros.values().stream()
    .filter(Libro::isDisponible)
    .collect(Collectors.toList());
```

### 8. **Separación de Responsabilidades**
- Modelo (entidades)
- Repositorio (persistencia)
- Servicio (lógica de negocio)

## 🔄 Extensibilidad

### Agregar un Nuevo Validador
```java
public class ValidadorHorarioBiblioteca implements IValidadorPrestamo {
    @Override
    public boolean puedePrestar(Usuario usuario, Libro libro) {
        // Validar horario de operación
        return /* lógica */;
    }
    
    @Override
    public String obtenerMensajeError() {
        return "La biblioteca está cerrada";
    }
}

// Agregar al ServicioBiblioteca
validadores.add(new ValidadorHorarioBiblioteca());
```

### Agregar Notificaciones por Email
```java
public class NotificacionEmail implements INotificacionService {
    @Override
    public void notificarPrestamo(Prestamo prestamo) {
        // Enviar email
    }
    
    @Override
    public void notificarDevolucion(Prestamo prestamo) {
        // Enviar email
    }
}

// Usar en ServicioBiblioteca
INotificacionService notificacionService = new NotificacionEmail();
```

## 📊 Salida del Programa

El sistema muestra:
- ✅ Registro exitoso de libros y usuarios
- 📤 Préstamos realizados con notificaciones
- 📥 Devoluciones procesadas
- ⚠️ Validaciones en acción (errores esperados)
- 📊 Resumen final del sistema

## 🎓 Conceptos Demostrados

1. **Principios SOLID** (todos aplicados)
2. **Inyección de Dependencias**
3. **Patrón Repository**
4. **Patrón Strategy** (validadores)
5. **Programación contra interfaces**
6. **Manejo de excepciones robusto**
7. **Código limpio y mantenible**
8. **Generics en Java**
9. **Optional para valores nulos**
10. **Streams y programación funcional**

## 📝 Notas Técnicas

- **Versión de Java**: 17 o superior (usa `void main()` preview feature)
- **No requiere dependencias externas**: Solo Java estándar
- **Persistencia**: En memoria (HashMap) - fácil de migrar a BD
- **Thread-safe**: No (para producción se recomienda `ConcurrentHashMap`)

## 🤝 Contribuciones

Este proyecto es un ejemplo educativo. Posibles mejoras:

- [ ] Persistencia en base de datos (MySQL, PostgreSQL)
- [ ] API REST con Spring Boot
- [ ] Frontend web
- [ ] Sistema de multas por retraso
- [ ] Búsqueda avanzada de libros
- [ ] Reserva de libros
- [ ] Sistema de categorías/géneros

## 📚 Documentación Adicional

Este proyecto incluye documentación detallada:

- **PRINCIPIOS_SOLID.md** - Explicación detallada de cada principio SOLID con ejemplos del proyecto
- **GUIA_EXTENSION.md** - Guía práctica de cómo extender el sistema sin modificar código existente

## 🎯 Resumen de Archivos del Proyecto

### Código Fuente (15 clases)
```
src/
├── Main.java                           # Demo completa del sistema
├── modelo/                             # Entidades (3 clases)
│   ├── Libro.java
│   ├── Usuario.java
│   └── Prestamo.java
├── repositorio/                        # Persistencia (4 clases)
│   ├── IRepositorio.java
│   ├── RepositorioLibros.java
│   ├── RepositorioUsuarios.java
│   └── RepositorioPrestamos.java
└── servicio/                           # Lógica de negocio (7 clases)
    ├── ServicioBiblioteca.java
    ├── IValidadorPrestamo.java
    ├── ValidadorDisponibilidadLibro.java
    ├── ValidadorUsuarioActivo.java
    ├── ValidadorLimitePrestamos.java
    ├── INotificacionService.java
    └── NotificacionConsola.java
```

### Métricas del Proyecto
- **Clases totales**: 15
- **Líneas de código**: ~1,500
- **Interfaces**: 3
- **Principios SOLID**: 5/5 ✅
- **Patrones de diseño**: Repository, Strategy, Dependency Injection

## 📄 Licencia

Proyecto educativo - Libre uso para aprendizaje

---

**Desarrollado con ❤️ aplicando Principios SOLID y Buenas Prácticas**

