# EstudianteRepository

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java:1)

## Proposito general

`EstudianteRepository` es la clase encargada de consultar la base de datos institucional de la universidad para recuperar objetos `EstudianteUniversidad`. Su responsabilidad principal es ejecutar consultas de solo lectura sobre la tabla `estudiantes`.

## Atributos

Esta clase no tiene atributos de instancia ni constantes de clase.

### Que implica no tener atributos

- No guarda estado interno entre una operacion y otra.
- Cada metodo abre su propia conexion con `ConexionUniversidadBD.obtenerConexion()`.
- La clase funciona como un repositorio de consulta: recibe criterios de busqueda, ejecuta SQL y devuelve resultados.

### Observacion de arquitectura

`EstudianteRepository` pertenece al contexto de universidad. No registra usuarios de biblioteca ni consulta prestamos, sanciones o libros; solo accede a la base institucional de estudiantes.

## Metodos

## `buscarPorId(int idUniversidad)`

Ubicacion: [EstudianteRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java:16)

### Proposito

Buscar un estudiante especifico usando su identificador interno de la base universitaria.

### Parametros

- `idUniversidad`: identificador numerico del estudiante en la base institucional.

### Flujo interno

1. Define un `SELECT` que recupera las columnas principales de la tabla `estudiantes`.
2. Abre una conexion a la base institucional.
3. Prepara la consulta.
4. Coloca el valor de `idUniversidad` en el parametro `?`.
5. Ejecuta `executeQuery()`.
6. Si existe una fila, construye un objeto `EstudianteUniversidad` mediante `mapear(rs)`.
7. Devuelve el resultado envuelto en `Optional`.

### Valor de retorno

- `Optional` con un `EstudianteUniversidad` si existe el registro.
- `Optional.empty()` si no existe.

### Observaciones

- Si ocurre un error SQL, no devuelve vacio silenciosamente; lanza `IllegalStateException`.
- El repositorio no valida si el `id` es positivo; esa responsabilidad puede recaer en la capa de servicio.

## `buscarPorMatricula(String matricula)`

Ubicacion: [EstudianteRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java:38)

### Proposito

Buscar un estudiante a partir de su matricula institucional.

### Parametros

- `matricula`: clave academica del estudiante.

### Flujo interno

1. Define un `SELECT` filtrando por `matricula`.
2. Abre una conexion.
3. Prepara la consulta.
4. Asigna la matricula al parametro SQL.
5. Ejecuta la consulta.
6. Si hay coincidencia, convierte la fila a `EstudianteUniversidad`.
7. Regresa el resultado como `Optional`.

### Valor de retorno

- `Optional` con el estudiante si existe.
- `Optional.empty()` si no existe coincidencia.

### Observaciones

- El metodo asume que la matricula identifica de forma suficiente al estudiante.
- Si la base falla, se lanza `IllegalStateException` con la causa original.

## `buscarPorNombre(String texto)`

Ubicacion: [EstudianteRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java:60)

### Proposito

Buscar estudiantes por coincidencia parcial en nombre o apellidos.

### Parametros

- `texto`: cadena que se buscara dentro de `nombre`, `apellido_paterno` o `apellido_materno`.

### Flujo interno

1. Define un `SELECT` con `ILIKE` para busqueda parcial sin distinguir mayusculas.
2. Construye el patron `%texto%`.
3. Abre la conexion y prepara la consulta.
4. Asigna el mismo patron a los tres campos consultados.
5. Ejecuta la consulta.
6. Recorre el `ResultSet`.
7. Convierte cada fila en `EstudianteUniversidad`.
8. Devuelve una lista con cero o mas resultados.

### Valor de retorno

- Lista de `EstudianteUniversidad` encontrados.
- Lista vacia si no hay coincidencias.

### Observaciones

- El orden esta fijado por apellido paterno, apellido materno y nombre.
- El metodo no pagina resultados; si la base contiene muchos estudiantes, puede devolver listas grandes.

## `mapear(ResultSet rs)`

Ubicacion: [EstudianteRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/universidad/EstudianteRepository.java:86)

### Proposito

Construir un `EstudianteUniversidad` a partir de la fila actual del `ResultSet`.

### Parametros

- `rs`: cursor JDBC posicionado en una fila valida.

### Valor de retorno

- Un objeto `EstudianteUniversidad` con los datos leidos de la base.

### Observaciones

- Es un metodo privado de apoyo para evitar duplicar el mapeo en varias consultas.

## Dependencias usadas por la clase

- `EstudianteUniversidad`: modelo que representa al estudiante proveniente de la base institucional.
- `ConexionUniversidadBD`: clase utilitaria que entrega conexiones JDBC hacia la base de universidad.
- `java.sql.*`: API JDBC para `Connection`, `PreparedStatement`, `ResultSet` y `SQLException`.
- `Optional`: contenedor para resultados unicos que pueden no existir.
- `ArrayList` y `List`: estructuras para regresar multiples estudiantes.

## Resumen tecnico

`EstudianteRepository` es la puerta de acceso a la base de datos institucional de estudiantes. Sus metodos actuales son exclusivamente de lectura:

- `buscarPorId`: consulta por identificador institucional
- `buscarPorMatricula`: consulta por matricula
- `buscarPorNombre`: consulta por coincidencia textual

La clase ya cumple bien el rol de consulta, y su manejo de errores es mas fuerte que el de otros repositorios porque convierte errores SQL en excepciones de estado.
