# Clase `UsuarioRepository`

## Atributos

La clase no tiene atributos propios.

Cada método obtiene una conexión nueva cuando necesita consultar o modificar la base de datos de biblioteca.

## Ubicación de las clases

**Clase `UsuarioBiblioteca`:**

```text
uso.proyectoconstsoftware.model.biblioteca
```

**Clase `ConexionBibliotecaBD`:**

```text
uso.proyectoconstsoftware.util
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public UsuarioRepository() {
}
```

Al crear el repositorio no se consultan usuarios inmediatamente. Las operaciones se ejecutan cuando se llama a sus métodos.

## Métodos

### 1. `guardar(UsuarioBiblioteca usuario)`

```java
public UsuarioBiblioteca guardar(UsuarioBiblioteca usuario) {
    String sql = """
            INSERT INTO usuarios_biblioteca (estudiante_id_universidad, matricula, activo, fecha_registro)
            VALUES (?, ?, ?, ?)
            """;

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setInt(1, usuario.getIdEstudianteUniversidad());
        ps.setString(2, usuario.getMatricula());
        ps.setBoolean(3, usuario.isActivo());
        ps.setDate(4, Date.valueOf(usuario.getFechaRegistro()));

        int filas = ps.executeUpdate();
        if (filas == 0) {
            throw new IllegalStateException("No se inserto el usuario de biblioteca.");
        }

        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return new UsuarioBiblioteca(
                        rs.getInt(1),
                        usuario.getIdEstudianteUniversidad(),
                        usuario.getMatricula(),
                        usuario.isActivo(),
                        usuario.getFechaRegistro()
                );
            }
        }

        throw new IllegalStateException("La base de biblioteca no regreso el id del usuario.");
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible guardar el usuario de biblioteca.", e);
    }
}
```

Inserta un usuario en la tabla `usuarios_biblioteca`.

Primero coloca en el `PreparedStatement` el id del estudiante universitario, la matrícula, el estado activo y la fecha de registro.

Después ejecuta el `INSERT`. Si no se inserta ninguna fila, lanza una excepción.

Si la inserción funciona, intenta leer el identificador generado por la base de datos y retorna un nuevo objeto `UsuarioBiblioteca` con ese id.

### 2. `buscarPorId(int id)`

```java
public Optional<UsuarioBiblioteca> buscarPorId(int id) {
    String sql = """
            SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
            FROM usuarios_biblioteca
            WHERE id = ?
            """;

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(mapear(rs));
            }
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible consultar el usuario por id.", e);
    }

    return Optional.empty();
}
```

Busca un usuario de biblioteca por su identificador.

Si lo encuentra, convierte la fila en un objeto `UsuarioBiblioteca` y lo devuelve dentro de un `Optional`. Si no encuentra nada, retorna `Optional.empty()`.

### 3. `buscarPorMatricula(String matricula)`

```java
public Optional<UsuarioBiblioteca> buscarPorMatricula(String matricula) {
    String sql = """
            SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
            FROM usuarios_biblioteca
            WHERE matricula = ?
            """;

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setString(1, matricula);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(mapear(rs));
            }
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible consultar el usuario por matricula.", e);
    }

    return Optional.empty();
}
```

Consulta si existe un usuario registrado con una matrícula específica.

Este método es útil para iniciar procesos que parten de la matrícula, por ejemplo registrar un préstamo.

### 4. `existePorMatricula(String matricula)`

```java
public boolean existePorMatricula(String matricula) {
    String sql = "SELECT 1 FROM usuarios_biblioteca WHERE matricula = ?";

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setString(1, matricula);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible validar si el usuario ya existe.", e);
    }
}
```

Valida si ya existe un usuario de biblioteca con la matrícula recibida.

La consulta usa `SELECT 1` porque no necesita traer todos los datos del usuario. Solo necesita saber si hay al menos una fila.

Si `rs.next()` devuelve `true`, significa que sí existe. Si devuelve `false`, no hay registro con esa matrícula.

### 5. `listarTodos()`

```java
public List<UsuarioBiblioteca> listarTodos() {
    String sql = """
            SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
            FROM usuarios_biblioteca
            ORDER BY fecha_registro DESC, id DESC
            """;

    List<UsuarioBiblioteca> usuarios = new ArrayList<>();

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            usuarios.add(mapear(rs));
        }
    } catch (SQLException e) {
        throw new IllegalStateException("No fue posible listar los usuarios de biblioteca.", e);
    }

    return usuarios;
}
```

Consulta todos los usuarios registrados en biblioteca.

Los ordena por fecha de registro descendente y después por id descendente. Así, los registros más recientes aparecen primero.

Cada fila se convierte en `UsuarioBiblioteca` mediante `mapear(...)` y se agrega a la lista de retorno.

### 6. `mapear(ResultSet rs)`

```java
private UsuarioBiblioteca mapear(ResultSet rs) throws SQLException {
    return new UsuarioBiblioteca(
            rs.getInt("id"),
            rs.getInt("estudiante_id_universidad"),
            rs.getString("matricula"),
            rs.getBoolean("activo"),
            rs.getDate("fecha_registro").toLocalDate()
    );
}
```

Convierte una fila de la tabla `usuarios_biblioteca` en un objeto `UsuarioBiblioteca`.

También transforma la fecha SQL en `LocalDate` mediante `toLocalDate()`.
