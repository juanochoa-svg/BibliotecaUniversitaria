# Clase `LibroRepository`

## Atributos

```java
private static final String COLUMNA_EJEMPLARES_TOTALES = "ejemplares_totales";
private static final String COLUMNA_PRESTADOS = "prestados";
private static final String COLUMNA_DISPONIBLES = "disponibles";
```

## Ubicación de las clases

**Clase `Libro`:**

```text
uso.proyectoconstsoftware.model
```

**Clase `ConexionBibliotecaBD`:**

```text
uso.proyectoconstsoftware.util
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public LibroRepository() {
}
```

Al crear un objeto de esta clase no se abre una conexión inmediatamente. Cada método abre su propia conexión cuando necesita consultar o modificar la base de datos.

## Métodos

### 1. `guardar(Libro libro)`

```java
public boolean guardar(Libro libro) {
    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = prepararInsert(conexion, libro)) {

        int filasAfectadas = ps.executeUpdate();

        if (filasAfectadas > 0) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    libro.setId(rs.getInt(1));
                }
            }
            return true;
        }

        return false;

    } catch (SQLException e) {
        System.out.println("Error al guardar libro: " + e.getMessage());
        return false;
    }
}
```

Obtiene una conexión a la base de datos de biblioteca y prepara una sentencia `INSERT` usando el método privado `prepararInsert(...)`.

Después ejecuta la sentencia. Si se insertó al menos una fila, intenta recuperar el identificador generado por la base de datos y lo coloca dentro del objeto `libro`.

Si todo sale bien, retorna `true`. Si no se insertó ninguna fila o ocurre un error SQL, retorna `false`.

### 2. `prepararInsert(Connection conexion, Libro libro)`

```java
private PreparedStatement prepararInsert(Connection conexion, Libro libro) throws SQLException {
    boolean tieneColumnasCatalogo = tieneColumnasCatalogo(conexion);
    String sql = tieneColumnasCatalogo
            ? "INSERT INTO libros (titulo, autor, anio, edicion, lugar, ejemplares_totales, prestados, disponibles) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
            : "INSERT INTO libros (titulo, autor, anio, edicion, lugar) VALUES (?, ?, ?, ?, ?)";

    PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    ps.setString(1, libro.getTitulo());
    ps.setString(2, libro.getAutor());
    ps.setString(3, libro.getAnio());
    ps.setString(4, libro.getEdicion());
    ps.setString(5, libro.getLugar());

    if (tieneColumnasCatalogo) {
        ps.setInt(6, libro.getEjemplaresTotales());
        ps.setInt(7, libro.getPrestados());
        ps.setInt(8, libro.getDisponibles());
    }

    return ps;
}
```

Primero revisa si la tabla `libros` tiene las columnas completas del catálogo: `ejemplares_totales`, `prestados` y `disponibles`.

Si esas columnas existen, prepara un `INSERT` con los nueve datos que usa la tabla de catálogo. Si no existen, prepara un `INSERT` compatible con la estructura anterior de la tabla.

Finalmente, coloca los valores del objeto `Libro` dentro del `PreparedStatement` y lo retorna.

### 3. `buscarPorId(int id)`

```java
public Libro buscarPorId(int id) {
    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE id = ?")) {

        ps.setInt(1, id);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapearLibro(rs);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error al buscar libro por ID: " + e.getMessage());
    }

    return null;
}
```

Busca un libro por su identificador. Para construir la consulta usa `sqlSelectLibros(...)`, porque esa consulta depende de si la tabla tiene o no las columnas del catálogo.

Si encuentra un registro, lo convierte en un objeto `Libro` mediante `mapearLibro(...)`. Si no encuentra nada o ocurre un error, retorna `null`.

### 4. `listarTodos()`

```java
public List<Libro> listarTodos() {
    List<Libro> libros = new ArrayList<>();

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion));
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            libros.add(mapearLibro(rs));
        }

    } catch (SQLException e) {
        System.out.println("Error al listar libros: " + e.getMessage());
    }

    return libros;
}
```

Crea una lista vacía de libros y consulta todos los registros de la tabla `libros`.

Por cada fila encontrada, llama a `mapearLibro(...)` para construir un objeto `Libro` y agregarlo a la lista.

Al final retorna la lista. Si ocurre un error, imprime el mensaje y retorna la lista con lo que se haya podido cargar, normalmente vacía.

### 5. `actualizar(Libro libro)`

```java
public boolean actualizar(Libro libro) {
    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = prepararUpdate(conexion, libro)) {

        int filasAfectadas = ps.executeUpdate();
        return filasAfectadas > 0;

    } catch (SQLException e) {
        System.out.println("Error al actualizar libro: " + e.getMessage());
        return false;
    }
}
```

Obtiene una conexión y prepara una sentencia `UPDATE` usando el método privado `prepararUpdate(...)`.

Después ejecuta la actualización. Si la base de datos reporta que se modificó al menos una fila, retorna `true`. Si no se modificó ninguna fila o ocurre un error, retorna `false`.

### 6. `prepararUpdate(Connection conexion, Libro libro)`

```java
private PreparedStatement prepararUpdate(Connection conexion, Libro libro) throws SQLException {
    boolean tieneColumnasCatalogo = tieneColumnasCatalogo(conexion);
    String sql = tieneColumnasCatalogo
            ? "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ?, ejemplares_totales = ?, prestados = ?, disponibles = ? WHERE id = ?"
            : "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ? WHERE id = ?";

    PreparedStatement ps = conexion.prepareStatement(sql);
    ps.setString(1, libro.getTitulo());
    ps.setString(2, libro.getAutor());
    ps.setString(3, libro.getAnio());
    ps.setString(4, libro.getEdicion());
    ps.setString(5, libro.getLugar());

    if (tieneColumnasCatalogo) {
        ps.setInt(6, libro.getEjemplaresTotales());
        ps.setInt(7, libro.getPrestados());
        ps.setInt(8, libro.getDisponibles());
        ps.setInt(9, libro.getId());
    } else {
        ps.setInt(6, libro.getId());
    }

    return ps;
}
```

Construye la sentencia de actualización según la estructura real de la tabla.

Si la tabla tiene los campos del catálogo, actualiza también `ejemplares_totales`, `prestados` y `disponibles`. Si no los tiene, actualiza solo los datos bibliográficos básicos.

### 7. `eliminar(int id)`

```java
public boolean eliminar(int id) {
    String sql = "DELETE FROM libros WHERE id = ?";

    try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, id);

        int filasAfectadas = ps.executeUpdate();
        return filasAfectadas > 0;

    } catch (SQLException e) {
        System.out.println("Error al eliminar libro: " + e.getMessage());
        return false;
    }
}
```

Elimina un libro por su identificador.

Si la sentencia `DELETE` afecta al menos una fila, retorna `true`. Si no encuentra el libro o ocurre un error SQL, retorna `false`.

### 8. `sqlSelectLibros(Connection conexion)`

```java
private String sqlSelectLibros(Connection conexion) throws SQLException {
    if (tieneColumnasCatalogo(conexion)) {
        return "SELECT id, titulo, autor, anio, edicion, lugar, ejemplares_totales, prestados, disponibles FROM libros";
    }

    return "SELECT id, titulo, autor, anio, edicion, lugar, 1 AS ejemplares_totales, 0 AS prestados, 1 AS disponibles FROM libros";
}
```

Devuelve la consulta `SELECT` que se usará para leer libros.

Si la tabla tiene las columnas del catálogo, las consulta directamente. Si no las tiene, crea valores por defecto usando alias: `1` para ejemplares totales, `0` para prestados y `1` para disponibles.

### 9. `mapearLibro(ResultSet rs)`

```java
private Libro mapearLibro(ResultSet rs) throws SQLException {
    return new Libro(
            rs.getInt("id"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getString("anio"),
            rs.getString("edicion"),
            rs.getString("lugar"),
            rs.getInt(COLUMNA_EJEMPLARES_TOTALES),
            rs.getInt(COLUMNA_PRESTADOS),
            rs.getInt(COLUMNA_DISPONIBLES)
    );
}
```

Convierte una fila de la base de datos en un objeto `Libro`.

Toma los datos bibliográficos y también los conteos del catálogo. Por eso este método entrega objetos listos para mostrarse en la tabla de “Ver catálogo”.

### 10. `tieneColumnasCatalogo(Connection conexion)`

```java
private boolean tieneColumnasCatalogo(Connection conexion) throws SQLException {
    return existeColumna(conexion, COLUMNA_EJEMPLARES_TOTALES)
            && existeColumna(conexion, COLUMNA_PRESTADOS)
            && existeColumna(conexion, COLUMNA_DISPONIBLES);
}
```

Verifica si la tabla `libros` tiene las tres columnas necesarias para guardar la información completa del catálogo.

Solo retorna `true` si existen las tres columnas.

### 11. `existeColumna(Connection conexion, String columna)`

```java
private boolean existeColumna(Connection conexion, String columna) throws SQLException {
    try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "libros", columna)) {
        if (columnas.next()) {
            return true;
        }
    }

    try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "LIBROS", columna.toUpperCase())) {
        return columnas.next();
    }
}
```

Consulta los metadatos de la base de datos para saber si existe una columna.

Primero busca usando el nombre de la tabla y columna en minúsculas. Si no encuentra coincidencias, intenta con mayúsculas. Esto ayuda a trabajar con bases que reportan nombres de forma distinta.
