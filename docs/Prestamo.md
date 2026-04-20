# Clase `Prestamo`

## Atributos

```java
private final int id;
private final int usuarioId;
private final int libroId;
private final LocalDate fechaPrestamo;
private final LocalDate fechaLimite;
private LocalDate fechaDevolucionReal;
private EstadoPrestamo estado;
```

Estos atributos representan la información principal de un préstamo del catálogo.

## Ubicación de las clases

**Enum `EstadoPrestamo`:**

```text
uso.proyectoconstsoftware.model
```

**Clase `LocalDate`:**

```text
java.time
```

## Constructores

```java
public Prestamo(
        int id,
        int usuarioId,
        int libroId,
        LocalDate fechaPrestamo,
        LocalDate fechaLimite,
        LocalDate fechaDevolucionReal,
        EstadoPrestamo estado
) {
    this.id = id;
    this.usuarioId = usuarioId;
    this.libroId = libroId;
    this.fechaPrestamo = fechaPrestamo;
    this.fechaLimite = fechaLimite;
    this.fechaDevolucionReal = fechaDevolucionReal;
    this.estado = estado;
}
```

Inicializa todos los datos del préstamo.

El `id` puede ser `0` antes de guardarse, y el repositorio puede asignarle uno definitivo.

## Métodos

### 1. Getters

```java
public int getId()
public int getUsuarioId()
public int getLibroId()
public LocalDate getFechaPrestamo()
public LocalDate getFechaLimite()
public LocalDate getFechaDevolucionReal()
public EstadoPrestamo getEstado()
```

Retornan los datos almacenados en el préstamo.

### 2. `estaVencido(LocalDate hoy)`

```java
public boolean estaVencido(LocalDate hoy) {
    return estado == EstadoPrestamo.ACTIVO && hoy.isAfter(fechaLimite);
}
```

Verifica si el préstamo sigue activo y la fecha actual ya pasó la fecha límite.

Retorna `true` si está vencido y `false` si no.

### 3. `registrarDevolucion(LocalDate fechaDevolucion)`

```java
public void registrarDevolucion(LocalDate fechaDevolucion) {
    if (estado != EstadoPrestamo.ACTIVO) {
        throw new IllegalStateException("El préstamo no está activo.");
    }

    this.fechaDevolucionReal = fechaDevolucion;
    this.estado = EstadoPrestamo.DEVUELTO;
}
```

Solo permite registrar una devolución si el préstamo está activo.

Guarda la fecha real de devolución y cambia el estado a `DEVUELTO`.

### 4. `marcarComoVencido(LocalDate hoy)`

```java
public void marcarComoVencido(LocalDate hoy) {
    if (estaVencido(hoy)) {
        this.estado = EstadoPrestamo.VENCIDO;
    }
}
```

Si el préstamo está vencido, cambia su estado a `VENCIDO`.
