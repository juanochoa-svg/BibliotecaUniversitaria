# UsuarioRepository

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:1)

## Proposito general

`UsuarioRepository` es la clase encargada de persistir y consultar objetos `UsuarioBiblioteca` en la base de datos propia de biblioteca. Su responsabilidad principal es ejecutar operaciones sobre la tabla `usuarios_biblioteca`.

## Atributos

Esta clase no tiene atributos de instancia ni constantes de clase.

### Que implica no tener atributos

- No conserva estado entre una llamada y otra.
- Cada metodo abre su propia conexion con `ConexionBibliotecaBD.obtenerConexion()`.
- La clase funciona como un repositorio JDBC tradicional: recibe datos, ejecuta SQL y devuelve resultados.

### Observacion de arquitectura

`UsuarioRepository` pertenece al contexto de biblioteca. Aunque el usuario de biblioteca se construye a partir de un estudiante institucional, este repositorio no consulta la base de universidad; solo trabaja con la tabla local `usuarios_biblioteca`.

## Metodos

## `guardar(UsuarioBiblioteca usuario)`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:18)

### Proposito

Insertar un nuevo usuario de biblioteca a partir de un estudiante previamente seleccionado.

### Parametros

- `usuario`: objeto que contiene la referencia al estudiante institucional, la matricula, el estado activo y la fecha de registro.

### Flujo interno

1. Define un `INSERT` sobre `usuarios_biblioteca`.
2. Abre una conexion a la base de biblioteca.
3. Crea un `PreparedStatement` con `Statement.RETURN_GENERATED_KEYS`.
4. Copia los campos del objeto `usuario` al statement.
5. Ejecuta `executeUpdate()`.
6. Si no se inserta ninguna fila, lanza `IllegalStateException`.
7. Si la insercion fue correcta, intenta recuperar el `id` generado.
8. Si obtiene la llave, construye y devuelve un nuevo `UsuarioBiblioteca` persistido.

### Valor de retorno

- Un nuevo `UsuarioBiblioteca` con el `id` asignado por la base.

### Observaciones

- A diferencia de `LibroRepository`, este metodo no modifica el objeto recibido; crea y devuelve una nueva instancia.
- Si la base no regresa la llave generada, el metodo falla con excepcion.

## `buscarPorId(int id)`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:52)

### Proposito

Buscar un usuario de biblioteca por su identificador interno.

### Parametros

- `id`: identificador del usuario en la tabla `usuarios_biblioteca`.

### Flujo interno

1. Define un `SELECT` filtrando por `id`.
2. Abre una conexion.
3. Prepara la consulta.
4. Asigna el `id` al parametro SQL.
5. Ejecuta la consulta.
6. Si existe una fila, la convierte a `UsuarioBiblioteca` con `mapear(rs)`.
7. Devuelve el resultado como `Optional`.

### Valor de retorno

- `Optional` con el usuario si existe.
- `Optional.empty()` si no existe.

## `buscarPorMatricula(String matricula)`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:74)

### Proposito

Buscar un usuario de biblioteca a partir de la matricula del estudiante origen.

### Parametros

- `matricula`: matricula asociada al estudiante registrado en biblioteca.

### Flujo interno

1. Define un `SELECT` filtrando por `matricula`.
2. Abre la conexion.
3. Prepara la consulta.
4. Asigna la matricula recibida.
5. Ejecuta `executeQuery()`.
6. Si encuentra una fila, la transforma con `mapear(rs)`.
7. Regresa el resultado como `Optional`.

### Valor de retorno

- `Optional` con el usuario si existe.
- `Optional.empty()` si no existe coincidencia.

## `existePorMatricula(String matricula)`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:96)

### Proposito

Validar rapidamente si una matricula ya fue registrada en la base de biblioteca.

### Parametros

- `matricula`: matricula a comprobar.

### Flujo interno

1. Ejecuta `SELECT 1 FROM usuarios_biblioteca WHERE matricula = ?`.
2. Abre la conexion y prepara la consulta.
3. Asigna la matricula.
4. Ejecuta la consulta.
5. Devuelve `true` si existe al menos una fila.

### Valor de retorno

- `true`: si ya existe un usuario con esa matricula.
- `false`: si no existe.

### Observaciones

- Es un metodo util para evitar altas duplicadas antes de intentar insertar.

## `listarTodos()`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:111)

### Proposito

Recuperar todos los usuarios registrados en biblioteca.

### Flujo interno

1. Define un `SELECT` sobre `usuarios_biblioteca`.
2. Ordena por `fecha_registro` descendente y despues por `id`.
3. Abre conexion, prepara consulta y ejecuta `executeQuery()`.
4. Recorre cada fila.
5. Convierte cada fila en `UsuarioBiblioteca`.
6. Devuelve una lista con los resultados.

### Valor de retorno

- Lista con cero o mas usuarios de biblioteca.

### Observaciones

- Nunca devuelve `null`.
- El orden ya viene definido por el SQL.

## `mapear(ResultSet rs)`

Ubicacion: [UsuarioRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/biblioteca/UsuarioRepository.java:132)

### Proposito

Construir un `UsuarioBiblioteca` a partir de la fila actual del `ResultSet`.

### Valor de retorno

- Objeto `UsuarioBiblioteca` con los datos ya mapeados.

### Observaciones

- Centraliza el mapeo y evita repetir conversiones en varios metodos.

## Dependencias usadas por la clase

- `UsuarioBiblioteca`: modelo de biblioteca que representa a un estudiante ya registrado localmente.
- `ConexionBibliotecaBD`: clase utilitaria que entrega conexiones JDBC hacia la base de biblioteca.
- `java.sql.*`: API JDBC para conexiones, statements, `ResultSet` y `SQLException`.
- `Optional`: tipo de retorno para busquedas unicas.
- `ArrayList` y `List`: estructuras para resultados multiples.

## Resumen tecnico

`UsuarioRepository` representa la capa de acceso a datos para usuarios de biblioteca. Sus metodos actuales cubren operaciones esenciales:

- `guardar`: crea el registro local en biblioteca
- `buscarPorId`: consulta por identificador interno
- `buscarPorMatricula`: consulta por matricula
- `existePorMatricula`: valida duplicados
- `listarTodos`: recupera todos los registros

La clase ya esta orientada a produccion porque trabaja con JDBC real y separa claramente la base de biblioteca del resto del sistema.
