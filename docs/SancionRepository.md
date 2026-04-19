# Clase `SancionRepository`

## Atributos

```java
private final Map<Integer, Sancion> sancionesPorId = new LinkedHashMap<>();
private int siguienteId = 1;
```

## Ubicación de las clases

**Clase `Sancion`:**

```text
uso.proyectoconstsoftware.model
```

**Clase `Prestamo`:**

```text
uso.proyectoconstsoftware.model
```

**Enum `EstadoSancion`:**

```text
uso.proyectoconstsoftware.model
```

## Constructores

La clase no declara un constructor propio. Java utiliza un constructor por defecto:

```java
public SancionRepository() {
}
```

Al crear un objeto, se inicializa el mapa `sancionesPorId` y el contador `siguienteId` comienza en `1`.

## Métodos

### 1. `guardar(Sancion sancion)`

```java
public Sancion guardar(Sancion sancion) {
    int id = sancion.getId() > 0 ? sancion.getId() : siguienteId++;
    Sancion persistida = new Sancion(
            id,
            sancion.getUsuarioId(),
            sancion.getPrestamoId(),
            sancion.getFechaInicio(),
            sancion.getDias(),
            sancion.getMotivo(),
            sancion.getEstado()
    );
    sancionesPorId.put(id, persistida);
    return persistida;
}
```

Primero decide qué identificador usará la sanción. Si el objeto ya tiene un `id` mayor que cero, usa ese valor. Si no, usa el contador `siguienteId` y lo incrementa.

Después crea una nueva sanción con los mismos datos, pero con el identificador correcto.

Finalmente, guarda la sanción en el mapa `sancionesPorId` y retorna el objeto guardado.

### 2. `buscarSancionesActivasPorUsuario(int usuarioId)`

```java
public java.util.List<Sancion> buscarSancionesActivasPorUsuario(int usuarioId) {
    LocalDate hoy = LocalDate.now();
    return sancionesPorId.values().stream()
            .filter(sancion -> sancion.getUsuarioId() == usuarioId)
            .filter(sancion -> sancion.estaActiva(hoy))
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
}
```

Primero obtiene la fecha actual mediante `LocalDate.now()`.

Después recorre todas las sanciones guardadas y aplica dos filtros. El primer filtro conserva solo las sanciones del usuario indicado. El segundo filtro conserva solo las sanciones que siguen activas en la fecha actual.

El método retorna una lista de sanciones activas. Si el usuario no tiene sanciones activas, se devuelve una lista vacía.

### 3. `crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio)`

```java
public static Sancion crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio) {
    return new Sancion(
            0,
            prestamo.getUsuarioId(),
            prestamo.getId(),
            fechaInicio,
            dias,
            "Retraso en la devolucion del libro",
            EstadoSancion.ACTIVA
    );
}
```

Este método es estático, por lo que puede llamarse sin crear un objeto `SancionRepository`.

Crea una sanción nueva a partir de un préstamo retrasado. Usa `0` como identificador inicial, toma el usuario y el préstamo desde el objeto `Prestamo`, recibe los días de sanción y la fecha de inicio, coloca el motivo de retraso y marca la sanción como `ACTIVA`.
