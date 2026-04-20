# Clase `EstudianteUniversidad`

## Atributos

```java
private final int idEstudianteUniversidad;
private final String matricula;
private final String nombre;
private final String apellidoPaterno;
private final String apellidoMaterno;
private final String plantel;
private final int materiasInscritas;
private final String correo;
```

Estos atributos representan la información institucional de un estudiante.

## Ubicación de las clases

```text
uso.proyectoconstsoftware.model.universidad
```

## Constructores

```java
public EstudianteUniversidad(
        int idEstudianteUniversidad,
        String matricula,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String plantel,
        int materiasInscritas,
        String correo
) {
    this.idEstudianteUniversidad = idEstudianteUniversidad;
    this.matricula = matricula;
    this.nombre = nombre;
    this.apellidoPaterno = apellidoPaterno;
    this.apellidoMaterno = apellidoMaterno;
    this.plantel = plantel;
    this.materiasInscritas = materiasInscritas;
    this.correo = correo;
}
```

Inicializa todos los datos del estudiante tal como vienen de la base universitaria.

## Métodos

### 1. Getters

```java
public int getIdEstudianteUniversidad()
public String getMatricula()
public String getNombre()
public String getApellidoPaterno()
public String getApellidoMaterno()
public String getPlantel()
public int getMateriasInscritas()
public String getCorreo()
```

Retornan los datos institucionales del estudiante.

### 2. `getNombreCompleto()`

```java
public String getNombreCompleto() {
    return String.join(" ", nombre, apellidoPaterno, apellidoMaterno).trim();
}
```

Une el nombre, apellido paterno y apellido materno en una sola cadena.

El método usa `trim()` para eliminar espacios sobrantes al inicio o al final.
