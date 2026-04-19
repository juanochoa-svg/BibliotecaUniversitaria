# Clase `PrestamoService`

## Atributos

```java
private final UsuarioRepository usuarioRepository;
private final LibroRepository libroRepository;
private final PrestamoRepository prestamoRepository;
private final SancionRepository sancionRepository;
```

## Ubicación de las clases

**Clase `UsuarioRepository`:**

```text
uso.proyectoconstsoftware.repository.biblioteca
```

**Clase `LibroRepository`:**

```text
uso.proyectoconstsoftware.repository
```

**Clase `PrestamoRepository`:**

```text
uso.proyectoconstsoftware.repository
```

**Clase `SancionRepository`:**

```text
uso.proyectoconstsoftware.repository
```

## Constructores

```java
public PrestamoService() {
    this(
            new UsuarioRepository(),
            new LibroRepository(),
            new PrestamoRepository(),
            new SancionRepository()
    );
}
```

El constructor sin parámetros crea las dependencias necesarias y llama al constructor principal de la misma clase:

```java
public PrestamoService(
        UsuarioRepository usuarioRepository,
        LibroRepository libroRepository,
        PrestamoRepository prestamoRepository,
        SancionRepository sancionRepository
) {
    this.usuarioRepository = usuarioRepository;
    this.libroRepository = libroRepository;
    this.prestamoRepository = prestamoRepository;
    this.sancionRepository = sancionRepository;
}
```

Entonces, el constructor principal recibe los repositorios desde afuera y los asigna a los atributos. Esto permite usar repositorios reales o repositorios simulados en pruebas.

## Métodos

### 1. `registrarPrestamo(String matricula, int libroId)`

```java
public Prestamo registrarPrestamo(String matricula, int libroId) {
    UsuarioBiblioteca usuario = usuarioRepository.buscarPorMatricula(matricula)
            .orElseThrow(() -> new IllegalArgumentException("No existe un usuario con esa matricula."));

    if (usuarioTieneSancionActiva(usuario.getIdUsuarioBiblioteca())) {
        throw new IllegalStateException("El usuario tiene una sancion activa.");
    }

    Libro libro = libroRepository.buscarPorId(libroId);
    if (libro == null) {
        throw new IllegalArgumentException("No existe un libro con ese id.");
    }

    LocalDate hoy = LocalDate.now();
    Prestamo prestamo = new Prestamo(
            0,
            usuario.getIdUsuarioBiblioteca(),
            libro.getId(),
            hoy,
            hoy.plusDays(7),
            null,
            EstadoPrestamo.ACTIVO
    );

    return prestamoRepository.guardar(prestamo);
}
```

Primero busca al usuario de biblioteca por matrícula. El método `buscarPorMatricula(...)` devuelve un `Optional<UsuarioBiblioteca>`.

Si el usuario no existe, se lanza una `IllegalArgumentException`.

Después valida si el usuario tiene una sanción activa usando el método `usuarioTieneSancionActiva(...)`. Si tiene una sanción activa, se lanza una `IllegalStateException` y el préstamo no continúa.

Luego busca el libro por su identificador. Si el repositorio retorna `null`, significa que no existe un libro con ese id y se lanza una excepción.

Si el usuario y el libro son válidos, se crea un objeto `Prestamo`:

- `0` como id inicial,
- el id del usuario de biblioteca,
- el id del libro,
- la fecha actual como fecha de préstamo,
- siete días después como fecha límite,
- `null` como fecha de devolución real,
- estado `ACTIVO`.

Finalmente, el préstamo se guarda mediante `prestamoRepository.guardar(prestamo)` y se retorna el objeto persistido.

### 2. `devolverLibro(int prestamoId)`

```java
public Prestamo devolverLibro(int prestamoId) {
    Prestamo prestamo = prestamoRepository.buscarPorId(prestamoId)
            .orElseThrow(() -> new IllegalArgumentException("No existe un prestamo con ese id."));

    LocalDate hoy = LocalDate.now();
    prestamo.registrarDevolucion(hoy);
    prestamoRepository.actualizar(prestamo);

    if (hoy.isAfter(prestamo.getFechaLimite())) {
        List<Sancion> sanciones = sancionRepository.buscarSancionesActivasPorUsuario(prestamo.getUsuarioId());
        if (sanciones.isEmpty()) {
            sancionRepository.guardar(SancionRepository.crearPorRetraso(prestamo, 3, hoy));
        }
    }

    return prestamo;
}
```

Primero busca el préstamo por su identificador. Si no existe, lanza una `IllegalArgumentException`.

Después obtiene la fecha actual y llama a `registrarDevolucion(hoy)` sobre el objeto `Prestamo`. Ese método cambia el estado del préstamo y registra la fecha de devolución real.

Luego actualiza el préstamo en el repositorio.

Si la fecha actual es posterior a la fecha límite, significa que el libro se devolvió tarde. En ese caso consulta si el usuario ya tiene sanciones activas.

Si no tiene sanciones activas, crea y guarda una nueva sanción por retraso usando `SancionRepository.crearPorRetraso(prestamo, 3, hoy)`.

Finalmente, retorna el préstamo actualizado.

### 3. `usuarioTieneSancionActiva(int usuarioId)`

```java
public boolean usuarioTieneSancionActiva(int usuarioId) {
    return sancionRepository.buscarSancionesActivasPorUsuario(usuarioId).stream()
            .anyMatch(sancion -> sancion.estaActiva(LocalDate.now()));
}
```

Consulta las sanciones activas del usuario en `SancionRepository`.

Después usa `stream()` y `anyMatch(...)` para verificar si al menos una sanción está activa en la fecha actual.

El método retorna `true` si encuentra una sanción activa y `false` si no encuentra ninguna.
