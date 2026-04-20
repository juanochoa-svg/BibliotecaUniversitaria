# Clase `Sancion`

## Atributos

```java
private final int id;
private final int usuarioId;
private final int prestamoId;
private final LocalDate fechaInicio;
private final int dias;
private final String motivo;
private EstadoSancion estado;
```

Estos atributos guardan los datos de una sanción aplicada a un usuario.

## Ubicación de las clases

**Enum `EstadoSancion`:**

```text
uso.proyectoconstsoftware.model
```

**Clase `LocalDate`:**

```text
java.time
```

## Constructores

```java
public Sancion(
        int id,
        int usuarioId,
        int prestamoId,
        LocalDate fechaInicio,
        int dias,
        String motivo,
        EstadoSancion estado
) {
    if (dias < 0) {
        throw new IllegalArgumentException("Los dias de sancion no pueden ser negativos.");
    }

    this.id = id;
    this.usuarioId = usuarioId;
    this.prestamoId = prestamoId;
    this.fechaInicio = fechaInicio;
    this.dias = dias;
    this.motivo = motivo;
    this.estado = estado;
}
```

Inicializa una sanción.

Antes de asignar los valores, valida que los días de sanción no sean negativos. Si `dias` es menor que cero, lanza una excepción.

## Métodos

### 1. Getters

```java
public int getId()
public int getUsuarioId()
public int getPrestamoId()
public LocalDate getFechaInicio()
public int getDias()
public String getMotivo()
public EstadoSancion getEstado()
```

Retornan los datos guardados en la sanción.

### 2. `getFechaFin()`

```java
public LocalDate getFechaFin() {
    return fechaInicio.plusDays(dias);
}
```

Calcula la fecha en la que termina la sanción.

Para hacerlo, suma la cantidad de días de sanción a la fecha de inicio.

### 3. `estaActiva(LocalDate hoy)`

```java
public boolean estaActiva(LocalDate hoy) {
    return estado == EstadoSancion.ACTIVA && !hoy.isAfter(getFechaFin());
}
```

Verifica si la sanción está en estado `ACTIVA` y si la fecha actual todavía no supera la fecha de fin.

Retorna `true` si la sanción sigue activa.

### 4. `marcarCumplida(LocalDate hoy)`

```java
public void marcarCumplida(LocalDate hoy) {
    if (hoy.isAfter(getFechaFin())) {
        this.estado = EstadoSancion.CUMPLIDA;
    }
}
```

Si la fecha actual ya pasó la fecha final de la sanción, cambia el estado a `CUMPLIDA`.
