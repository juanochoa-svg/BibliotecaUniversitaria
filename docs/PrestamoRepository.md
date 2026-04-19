# Clase `PrestamoRepository`

## Atributos

```java
private final Map<Integer, Prestamo> prestamosPorId = new LinkedHashMap<>();
private int siguienteId = 1;
```

## Ubicación de las clases

**Clase `Prestamo`:**

```text
uso.proyectoconstsoftware.model
```

**Enum `EstadoPrestamo`:**

```text
uso.proyectoconstsoftware.model
```

## Constructores

La clase no declara un constructor propio. Por esa razón Java usa el constructor por defecto:

```java
public PrestamoRepository() {
}
```

Al crear un objeto de esta clase, se inicializa el mapa `prestamosPorId` y el contador `siguienteId` inicia con el valor `1`.

## Métodos

### 1. `guardar(Prestamo prestamo)`

```java
public Prestamo guardar(Prestamo prestamo) {
    int id = prestamo.getId() > 0 ? prestamo.getId() : siguienteId++;
    Prestamo persistido = new Prestamo(
            id,
            prestamo.getUsuarioId(),
            prestamo.getLibroId(),
            prestamo.getFechaPrestamo(),
            prestamo.getFechaLimite(),
            prestamo.getFechaDevolucionReal(),
            prestamo.getEstado()
    );
    prestamosPorId.put(id, persistido);
    return persistido;
}
```

Primero decide qué identificador usará el préstamo. Si el préstamo ya trae un `id` mayor que cero, conserva ese valor. Si no lo trae, usa el valor de `siguienteId` y después incrementa el contador.

Luego crea un nuevo objeto `Prestamo` llamado `persistido`. Esto permite guardar una copia con el identificador correcto.

Finalmente, guarda el préstamo en el mapa `prestamosPorId` usando el `id` como llave y retorna el objeto persistido.

### 2. `buscarPorId(int id)`

```java
public Optional<Prestamo> buscarPorId(int id) {
    return Optional.ofNullable(prestamosPorId.get(id));
}
```

Busca en el mapa un préstamo con el identificador recibido.

El método retorna un `Optional<Prestamo>`. Eso significa que puede contener un préstamo si se encontró uno, o puede estar vacío si no existe un registro con ese `id`.

### 3. `actualizar(Prestamo prestamo)`

```java
public boolean actualizar(Prestamo prestamo) {
    if (!prestamosPorId.containsKey(prestamo.getId())) {
        return false;
    }
    prestamosPorId.put(prestamo.getId(), prestamo);
    return true;
}
```

Primero verifica si ya existe un préstamo con el `id` del objeto recibido. Si no existe, retorna `false`.

Si el préstamo sí existe, reemplaza el valor guardado en el mapa y retorna `true`.

### 4. `buscarActivos()`

```java
public java.util.List<Prestamo> buscarActivos() {
    return prestamosPorId.values().stream()
            .filter(prestamo -> prestamo.getEstado() == EstadoPrestamo.ACTIVO)
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
}
```

Recorre todos los préstamos guardados y filtra únicamente los que tienen estado `ACTIVO`.

El resultado se recolecta en una lista. Si no hay préstamos activos, se devuelve una lista vacía.

### 5. `buscarActivosPorUsuario(int usuarioId)`

```java
public java.util.List<Prestamo> buscarActivosPorUsuario(int usuarioId) {
    return prestamosPorId.values().stream()
            .filter(prestamo -> prestamo.getUsuarioId() == usuarioId)
            .filter(prestamo -> prestamo.getEstado() == EstadoPrestamo.ACTIVO)
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
}
```

Este método también recorre los préstamos guardados, pero aplica dos filtros.

Primero conserva solo los préstamos que pertenecen al usuario indicado por `usuarioId`. Después conserva únicamente los que tienen estado `ACTIVO`.

Finalmente, retorna una lista con esos préstamos activos del usuario.
