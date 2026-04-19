# Clase `EstudianteRepository`

## Atributos

La clase no tiene atributos propios.

Cada método abre una conexión cuando necesita consultar la base de datos institucional.

## Ubicación de las clases

**Clase `EstudianteUniversidad`:**

```text
uso.proyectoconstsoftware.model.universidad
```

**Clase `ConexionUniversidadBD`:**

```text
uso.proyectoconstsoftware.util
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public EstudianteRepository() {
}
```

Al crear un objeto de esta clase no se carga ningún estudiante todavía. Las consultas se ejecutan hasta que se llama alguno de sus métodos.

## Métodos

### 1. `buscarPorId(int idUniversidad)`

```java
public Optional<EstudianteUniversidad> buscarPorId(int idUniversidad) {
    String sql = """
            SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
            FROM estudiantes
            WHERE id = ?
            """;

    try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, idUniversidad);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(mapear(rs));
            }
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible consultar el estudiante por id.", e);
    }

    return Optional.empty();
}
```

Construye una consulta SQL para buscar un estudiante por el campo `id`.

Después abre una conexión a la base universitaria, coloca el identificador en el `PreparedStatement` y ejecuta la consulta.

Si encuentra una fila, la convierte en un objeto `EstudianteUniversidad` mediante `mapear(...)` y la envuelve en un `Optional`. Si no encuentra nada, retorna `Optional.empty()`.

Si ocurre un error SQL, lanza una `IllegalStateException`.

### 2. `buscarPorMatricula(String matricula)`

```java
public Optional<EstudianteUniversidad> buscarPorMatricula(String matricula) {
    String sql = """
            SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
            FROM estudiantes
            WHERE matricula = ?
            """;

    try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setString(1, matricula);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(mapear(rs));
            }
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible consultar el estudiante por matricula.", e);
    }

    return Optional.empty();
}
```

Busca un estudiante usando su matrícula.

El método retorna un `Optional<EstudianteUniversidad>`. Si existe un estudiante con esa matrícula, el `Optional` contiene el objeto. Si no existe, se retorna vacío.

Este método es usado por servicios como `RegistroUsuarioService` para verificar que un alumno exista en la base universitaria antes de registrarlo en biblioteca.

### 3. `buscarPorNombre(String texto)`

```java
public List<EstudianteUniversidad> buscarPorNombre(String texto) {
    String sql = """
            SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
            FROM estudiantes
            WHERE nombre ILIKE ? OR apellido_paterno ILIKE ? OR apellido_materno ILIKE ?
            ORDER BY apellido_paterno, apellido_materno, nombre
            """;

    List<EstudianteUniversidad> estudiantes = new ArrayList<>();
    String patron = "%" + texto + "%";

    try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setString(1, patron);
        ps.setString(2, patron);
        ps.setString(3, patron);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                estudiantes.add(mapear(rs));
            }
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible buscar estudiantes por nombre.", e);
    }

    return estudiantes;
}
```

Busca estudiantes por coincidencias en nombre, apellido paterno o apellido materno.

La variable `patron` agrega `%` al inicio y al final del texto recibido. Eso permite encontrar coincidencias parciales.

La consulta usa `ILIKE`, por lo que la búsqueda no depende de mayúsculas o minúsculas en PostgreSQL.

Cada fila encontrada se convierte en `EstudianteUniversidad` y se agrega a la lista que se retorna al final.

### 4. `mapear(ResultSet rs)`

```java
private EstudianteUniversidad mapear(ResultSet rs) throws SQLException {
    return new EstudianteUniversidad(
            rs.getInt("id"),
            rs.getString("matricula"),
            rs.getString("nombre"),
            rs.getString("apellido_paterno"),
            rs.getString("apellido_materno"),
            rs.getString("plantel"),
            rs.getInt("materias_inscritas"),
            rs.getString("correo")
    );
}
```

Este método privado convierte una fila del `ResultSet` en un objeto `EstudianteUniversidad`.

Toma de la base de datos los datos institucionales del alumno: identificador, matrícula, nombre, apellidos, plantel, materias inscritas y correo.
