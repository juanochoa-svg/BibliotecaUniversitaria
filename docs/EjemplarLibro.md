# Clase `EjemplarLibro`

## Atributos

```java
private int numEjemplar;
private EstadoLibro estado;
```

`EjemplarLibro` hereda los atributos de `Libro` y agrega el número de ejemplar físico y su estado.

## Ubicación de las clases

**Clase `Libro`:**

```text
uso.proyectoconstsoftware.model
```

**Enum `EstadoLibro`:**

```text
uso.proyectoconstsoftware.model
```

## Constructores

### 1. Constructor sin `id`

```java
public EjemplarLibro(
        String titulo,
        String autor,
        String anio,
        String edicion,
        String lugar,
        EstadoLibro estado,
        int numEjemplar) {
    super(titulo, autor, anio, edicion, lugar);
    this.estado = estado;
    this.numEjemplar = numEjemplar;
}
```

Construye un ejemplar a partir de datos de libro, estado y número de ejemplar.

### 2. Constructor con `id`

```java
public EjemplarLibro(
        int id,
        String titulo,
        String autor,
        String anio,
        String edicion,
        String lugar,
        EstadoLibro estado,
        int numEjemplar) {
    super(id, titulo, autor, anio, edicion, lugar);
    this.estado = estado;
    this.numEjemplar = numEjemplar;
}
```

Se usa cuando el ejemplar ya tiene identificador heredado de `Libro`.

## Métodos

### 1. `getNumEjemplar()` y `setNumEjemplar(int numEjemplar)`

```java
public int getNumEjemplar()
public void setNumEjemplar(int numEjemplar)
```

Permiten consultar y modificar el número físico del ejemplar.

### 2. `getEstado()`

```java
public EstadoLibro getEstado() {
    return estado;
}
```

Retorna el estado actual del ejemplar.

### 3. `registrarPrestamo()`

```java
public EstadoLibro registrarPrestamo() {
    if (estado != EstadoLibro.DISPONIBLE) {
        throw new IllegalStateException("Solo se puede prestar un ejemplar disponible.");
    }

    setEstado(EstadoLibro.PRESTADO);
    return getEstado();
}
```

Valida que el ejemplar esté disponible.

Si lo está, cambia su estado a `PRESTADO`. Si no, lanza una excepción.

### 4. `registrarDevolucion()`

```java
public EstadoLibro registrarDevolucion() {
    if (estado != EstadoLibro.PRESTADO) {
        throw new IllegalStateException("Solo se puede devolver un ejemplar prestado.");
    }

    setEstado(EstadoLibro.DISPONIBLE);
    return getEstado();
}
```

Permite devolver un ejemplar solo si está prestado.

Después de la devolución, el estado vuelve a `DISPONIBLE`.

### 5. `quitarLibro()`

```java
public EstadoLibro quitarLibro() {
    if (estado == EstadoLibro.PRESTADO) {
        throw new IllegalStateException("No se puede retirar un ejemplar prestado.");
    }

    setEstado(EstadoLibro.NO_DISPONIBLE);
    return getEstado();
}
```

Retira un ejemplar del catálogo si no está prestado.

Si el ejemplar está prestado, lanza una excepción.
