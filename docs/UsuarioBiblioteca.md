# Clase `UsuarioBiblioteca`

## Atributos

```java
private final int idUsuarioBiblioteca;
private final int idEstudianteUniversidad;
private final String matricula;
private final boolean activo;
private final LocalDate fechaRegistro;
```

Estos atributos representan a un estudiante ya registrado como usuario de biblioteca.

## Ubicación de las clases

**Clase `LocalDate`:**

```text
java.time
```

## Constructores

```java
public UsuarioBiblioteca(int id, int idEstudianteUniversidad, String matricula, boolean activo, LocalDate fechaRegistro) {
    this.idUsuarioBiblioteca = id;
    this.idEstudianteUniversidad = idEstudianteUniversidad;
    this.matricula = matricula;
    this.activo = activo;
    this.fechaRegistro = fechaRegistro;
}
```

Inicializa todos los datos del usuario de biblioteca.

El parámetro `id` se guarda como `idUsuarioBiblioteca`.

## Métodos

### 1. `getIdUsuarioBiblioteca()`

```java
public int getIdUsuarioBiblioteca() {
    return idUsuarioBiblioteca;
}
```

Retorna el identificador del usuario dentro de la base de biblioteca.

### 2. `getIdEstudianteUniversidad()`

```java
public int getIdEstudianteUniversidad() {
    return idEstudianteUniversidad;
}
```

Retorna el identificador del estudiante en la base universitaria.

### 3. `getMatricula()`

```java
public String getMatricula() {
    return matricula;
}
```

Retorna la matrícula del estudiante.

### 4. `isActivo()`

```java
public boolean isActivo() {
    return activo;
}
```

Indica si el usuario de biblioteca está activo.

### 5. `getFechaRegistro()`

```java
public LocalDate getFechaRegistro() {
    return fechaRegistro;
}
```

Retorna la fecha en la que el estudiante fue registrado en biblioteca.
