# LibroRepository

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:1)

## Proposito general

`LibroRepository` es la clase encargada de hablar directamente con la base de datos para persistir y consultar objetos `Libro`. Su responsabilidad principal es ejecutar sentencias SQL sobre la tabla `libros`.

## Atributos

Esta clase no tiene atributos de instancia ni constantes de clase.

### Que implica no tener atributos

- No guarda estado interno entre una operacion y otra.
- Cada metodo abre su propia conexion con `ConexionBibliotecaBD.obtenerConexion()`.
- La clase funciona como un repositorio sin memoria local: recibe datos, ejecuta SQL y devuelve resultados.

### Observacion de arquitectura

`LibroRepository` pertenece al contexto de biblioteca. No consulta la base de datos institucional de universidad; solo trabaja contra la base local donde se almacenan los datos operativos de biblioteca.

## Metodos

## `guardar(Libro libro)`

Ubicacion: [LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:12)

### Proposito

Inserta un nuevo libro en la tabla `libros`.

### Parametros

- `libro`: objeto que contiene `titulo`, `autor`, `anio`, `edicion` y `lugar`.

### Flujo interno

1. Define el SQL `INSERT INTO libros (titulo, autor, anio, edicion, lugar) VALUES (?, ?, ?, ?, ?)`.
2. Abre una conexion a la base de datos.
3. Crea un `PreparedStatement` con `Statement.RETURN_GENERATED_KEYS`.
4. Copia los valores del objeto `Libro` al statement mediante `setString(...)`.
5. Ejecuta `executeUpdate()` para insertar el registro.
6. Si se afecto al menos una fila, intenta leer la llave generada.
7. Si encuentra la llave, asigna ese `id` al objeto `libro` recibido.
8. Devuelve `true` si el guardado fue exitoso; de lo contrario devuelve `false`.

### Valor de retorno

- `true`: cuando la insercion se realiza y afecta filas.
- `false`: cuando no se inserta ninguna fila o ocurre un `SQLException`.

### Observaciones

- El metodo modifica el objeto recibido, porque le asigna el `id` generado por la base.
- Usa `PreparedStatement`, lo cual evita interpolar valores manualmente en el SQL.
- En caso de error solo imprime un mensaje en consola.

## `buscarPorId(int id)`

Ubicacion: [LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:43)

### Proposito

Busca un libro especifico en la base usando su identificador.

### Parametros

- `id`: identificador numerico del libro a consultar.

### Flujo interno

1. Construye un `SELECT` filtrando por `id`.
2. Abre una conexion.
3. Prepara la consulta.
4. Coloca el valor de `id` en el parametro `?`.
5. Ejecuta `executeQuery()`.
6. Si existe una fila, crea un nuevo objeto `Libro` con los datos leidos del `ResultSet`.
7. Si no encuentra registros, devuelve `null`.

### Valor de retorno

- Un objeto `Libro` si el registro existe.
- `null` si no existe o si ocurre una excepcion SQL.

### Observaciones

- Este metodo no valida si el `id` es positivo; esa validacion se deja a capas superiores como `LibroService`.
- Si la consulta falla, el error se reduce a un `System.out.println`.

## `listarTodos()`

Ubicacion: [LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:71)

### Proposito

Recupera todos los libros registrados en la tabla `libros`.

### Flujo interno

1. Define el SQL `SELECT id, titulo, autor, anio, edicion, lugar FROM libros`.
2. Crea una lista vacia de tipo `List<Libro>`.
3. Abre conexion, prepara consulta y ejecuta `executeQuery()`.
4. Recorre cada fila del `ResultSet`.
5. Por cada fila construye un nuevo `Libro`.
6. Agrega cada libro a la lista.
7. Devuelve la lista, incluso si esta vacia.

### Valor de retorno

- Lista con todos los libros encontrados.
- Lista vacia si no hay registros o si ocurre un error.

### Observaciones

- Nunca devuelve `null`, lo cual simplifica el uso desde el servicio o la interfaz.
- El orden de los registros depende de la base porque el `SELECT` no tiene `ORDER BY`.

## `actualizar(Libro libro)`

Ubicacion: [LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:99)

### Proposito

Actualiza un libro existente en la base de datos.

### Parametros

- `libro`: objeto que debe incluir un `id` valido y los nuevos datos a guardar.

### Flujo interno

1. Define un `UPDATE` con los campos editables y una condicion `WHERE id = ?`.
2. Abre conexion y crea el `PreparedStatement`.
3. Asigna al statement los campos del libro.
4. Usa el `id` del libro como ultimo parametro.
5. Ejecuta `executeUpdate()`.
6. Devuelve `true` si se actualizo al menos una fila.

### Valor de retorno

- `true`: si la actualizacion afecto registros.
- `false`: si no hubo filas afectadas o si ocurrio una excepcion.

### Observaciones

- Si el `id` no existe en la base, el metodo no lanza error; solo devolvera `false`.
- Tampoco valida contenido del objeto; espera recibir datos ya revisados.

## `eliminar(int id)`

Ubicacion: [LibroRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/LibroRepository.java:121)

### Proposito

Elimina un libro de la tabla `libros` por su `id`.

### Parametros

- `id`: identificador del registro que se quiere borrar.

### Flujo interno

1. Define un `DELETE FROM libros WHERE id = ?`.
2. Abre conexion.
3. Prepara el statement.
4. Coloca el `id` recibido.
5. Ejecuta `executeUpdate()`.
6. Devuelve `true` si la base elimino alguna fila.

### Valor de retorno

- `true`: si el libro fue eliminado.
- `false`: si no existia o si hubo un error SQL.

### Observaciones

- El repositorio no pregunta antes de eliminar; solo ejecuta la instruccion.
- La responsabilidad de confirmar la accion deberia vivir en la interfaz o el servicio.

## Dependencias usadas por la clase

- `Libro`: modelo de datos que se persiste y reconstruye desde la base.
- `ConexionBibliotecaBD`: clase utilitaria que entrega conexiones JDBC hacia la base de biblioteca.
- `java.sql.*`: API JDBC para `Connection`, `PreparedStatement`, `ResultSet`, `Statement` y `SQLException`.
- `ArrayList` y `List`: estructuras para regresar colecciones de libros.

## Resumen tecnico

`LibroRepository` representa la capa de acceso a datos del modulo de libros. Cada metodo hace una operacion CRUD concreta:

- `guardar`: crea
- `buscarPorId`: lee un registro
- `listarTodos`: lee varios registros
- `actualizar`: modifica
- `eliminar`: borra

La clase ya es funcional, pero su manejo de errores todavia es basico porque solo escribe mensajes en consola.

Ademas, su diseno asume que:

- la tabla `libros` existe en la base de biblioteca
- la conexion a esa base ya fue configurada correctamente
- las validaciones de negocio mas fuertes viven fuera del repositorio, por ejemplo en `LibroService`
