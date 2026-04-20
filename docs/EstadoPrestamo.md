# Enum `EstadoPrestamo`

## Atributos

Este enum no declara atributos adicionales.

## Ubicación de las clases

```text
uso.proyectoconstsoftware.model
```

## Constructores

Los valores del enum se declaran directamente. No se crean con `new`.

## Valores

### 1. `ACTIVO`

```java
ACTIVO
```

Indica que el préstamo sigue vigente y el libro no ha sido devuelto.

### 2. `DEVUELTO`

```java
DEVUELTO
```

Indica que el usuario ya devolvió el libro.

### 3. `VENCIDO`

```java
VENCIDO
```

Indica que el préstamo pasó su fecha límite mientras seguía activo.
